package com.portfolio.pricefetcher.service.impl;

import com.portfolio.pricefetcher.dto.response.PriceResponseDto;
import com.portfolio.pricefetcher.entity.PriceCache;
import com.portfolio.pricefetcher.feign.PortfolioFeignClient;
import com.portfolio.pricefetcher.messaging.PriceEventPublisher;
import com.portfolio.pricefetcher.repository.PriceCacheRepository;
import com.portfolio.pricefetcher.service.PriceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class PriceServiceImpl implements PriceService {

    private static final String CACHE_PREFIX = "price:";

    private final PriceCacheRepository priceCacheRepository;
    private final PortfolioFeignClient portfolioFeignClient;
    private final PriceEventPublisher eventPublisher;
    private final StringRedisTemplate redisTemplate;
    private final RestTemplate restTemplate;
    private final long cacheTtl;
    private final String finnhubApiKey;
    private final String finnhubBaseUrl;

    public PriceServiceImpl(
            PriceCacheRepository priceCacheRepository,
            PortfolioFeignClient portfolioFeignClient,
            PriceEventPublisher eventPublisher,
            StringRedisTemplate redisTemplate,
            RestTemplate restTemplate,
            @Value("${price.cache.ttl:300}") long cacheTtl,
            @Value("${finnhub.api-key}") String finnhubApiKey,
            @Value("${finnhub.base-url:https://finnhub.io/api/v1}") String finnhubBaseUrl) {
        this.priceCacheRepository = priceCacheRepository;
        this.portfolioFeignClient = portfolioFeignClient;
        this.eventPublisher = eventPublisher;
        this.redisTemplate = redisTemplate;
        this.restTemplate = restTemplate;
        this.cacheTtl = cacheTtl;
        this.finnhubApiKey = finnhubApiKey;
        this.finnhubBaseUrl = finnhubBaseUrl;
    }

    @Override
    public PriceResponseDto getCurrentPrice(String symbol) {
        String upperSymbol = symbol.toUpperCase();
        String cacheKey = CACHE_PREFIX + upperSymbol;

        String cachedPrice = redisTemplate.opsForValue().get(cacheKey);
        if (cachedPrice != null) {
            log.debug("Redis cache HIT for symbol: {}", upperSymbol);
            Optional<PriceCache> dbEntry = priceCacheRepository.findBySymbol(upperSymbol);
            BigDecimal prev = dbEntry.map(PriceCache::getPreviousPrice).orElse(BigDecimal.ZERO);
            BigDecimal curr = new BigDecimal(cachedPrice);
            BigDecimal change = prev.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                    : curr.subtract(prev).divide(prev, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
            return PriceResponseDto.builder()
                    .symbol(upperSymbol)
                    .price(curr)
                    .previousPrice(prev)
                    .changePercent(change.setScale(2, RoundingMode.HALF_UP))
                    .source("redis-cache")
                    .updatedAt(LocalDateTime.now())
                    .build();
        }

        log.debug("Cache MISS for symbol: {}", upperSymbol);
        return fetchFromFinnhubAndCache(upperSymbol);
    }

    @Override
    public Map<String, BigDecimal> getBatchPrices(List<String> symbols) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (String symbol : symbols) {
            try {
                PriceResponseDto dto = getCurrentPrice(symbol);
                result.put(symbol.toUpperCase(), dto.getPrice());
            } catch (Exception e) {
                log.warn("Failed to fetch price for {}: {}", symbol, e.getMessage());
                result.put(symbol.toUpperCase(), BigDecimal.ZERO);
            }
        }
        return result;
    }

    @Override
    public PriceResponseDto forceRefresh(String symbol) {
        String upperSymbol = symbol.toUpperCase();
        redisTemplate.delete(CACHE_PREFIX + upperSymbol);
        return fetchFromFinnhubAndCache(upperSymbol);
    }

    @Override
    public void refreshAllActivePrices() {
        log.info("Scheduled Finnhub price refresh started at {}", LocalDateTime.now());
        List<String> symbols;
        try {
            symbols = portfolioFeignClient.getAllActiveSymbols();
        } catch (Exception e) {
            log.warn("Could not reach portfolio-service for symbols: {}", e.getMessage());
            return;
        }
        for (String symbol : symbols) {
            try {
                redisTemplate.delete(CACHE_PREFIX + symbol.toUpperCase());
                PriceResponseDto updated = fetchFromFinnhubAndCache(symbol.toUpperCase());
                eventPublisher.publishPriceUpdated(updated);
            } catch (Exception e) {
                log.error("Error refreshing price for {}: {}", symbol, e.getMessage());
            }
        }
        log.info("Scheduled price refresh completed. {} symbols updated.", symbols.size());
    }

    // ─── Finnhub Integration ────────────────────────────────────────────────────

    private PriceResponseDto fetchFromFinnhubAndCache(String symbol) {
        Optional<PriceCache> dbEntry = priceCacheRepository.findBySymbol(symbol);
        BigDecimal previousPrice = dbEntry.map(PriceCache::getCurrentPrice).orElse(BigDecimal.ZERO);

        BigDecimal newPrice = fetchPriceFromFinnhub(symbol, previousPrice);

        BigDecimal change = previousPrice.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : newPrice.subtract(previousPrice).divide(previousPrice, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));

        // Persist to DB
        PriceCache cache = dbEntry.orElse(PriceCache.builder().symbol(symbol).build());
        cache.setPreviousPrice(cache.getCurrentPrice() != null ? cache.getCurrentPrice() : BigDecimal.ZERO);
        cache.setCurrentPrice(newPrice);
        cache.setChangePercent(change);
        cache.setUpdatedAt(LocalDateTime.now());
        priceCacheRepository.save(cache);

        // Store in Redis with TTL
        redisTemplate.opsForValue().set(CACHE_PREFIX + symbol, newPrice.toPlainString(), cacheTtl, TimeUnit.SECONDS);

        return PriceResponseDto.builder()
                .symbol(symbol)
                .price(newPrice)
                .previousPrice(previousPrice)
                .changePercent(change.setScale(2, RoundingMode.HALF_UP))
                .source("finnhub")
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @SuppressWarnings("unchecked")
    private BigDecimal fetchPriceFromFinnhub(String symbol, BigDecimal fallback) {
        try {
            String url = finnhubBaseUrl + "/quote?symbol=" + symbol + "&token=" + finnhubApiKey;
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("c")) {
                Object currentPrice = response.get("c");
                if (currentPrice instanceof Number num && num.doubleValue() > 0) {
                    log.info("Finnhub price for {}: {}", symbol, currentPrice);
                    return BigDecimal.valueOf(num.doubleValue()).setScale(2, RoundingMode.HALF_UP);
                }
            }
            log.warn("Finnhub returned no valid price for {}, using fallback simulation", symbol);
        } catch (Exception e) {
            log.error("Finnhub API error for {}: {}", symbol, e.getMessage());
        }
        // Fallback: simulate small ±1% movement if Finnhub is unavailable
        double fluctuation = (Math.random() - 0.5) * 0.02;
        BigDecimal base = fallback.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.valueOf(100) : fallback;
        return base.multiply(BigDecimal.valueOf(1 + fluctuation)).setScale(2, RoundingMode.HALF_UP);
    }
}
