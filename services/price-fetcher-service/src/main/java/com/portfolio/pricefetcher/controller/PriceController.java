package com.portfolio.pricefetcher.controller;

import com.portfolio.pricefetcher.dto.response.PriceResponseDto;
import com.portfolio.pricefetcher.service.PriceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prices")
@Tag(name = "Price Fetcher Service", description = "Real-time stock prices via Finnhub.io — Redis cached with auto-refresh scheduler")
public class PriceController {

    private final PriceService priceService;
    private final RestTemplate restTemplate;
    private final String finnhubApiKey;
    private final String finnhubBaseUrl;

    public PriceController(PriceService priceService,
                           RestTemplate restTemplate,
                           @Value("${finnhub.api-key}") String finnhubApiKey,
                           @Value("${finnhub.base-url:https://finnhub.io/api/v1}") String finnhubBaseUrl) {
        this.priceService = priceService;
        this.restTemplate = restTemplate;
        this.finnhubApiKey = finnhubApiKey;
        this.finnhubBaseUrl = finnhubBaseUrl;
    }

    @GetMapping("/{symbol}")
    @Operation(summary = "Get current stock price (Redis cached, Finnhub sourced)")
    public ResponseEntity<PriceResponseDto> getCurrentPrice(@PathVariable String symbol) {
        return ResponseEntity.ok(priceService.getCurrentPrice(symbol));
    }

    @PostMapping("/batch")
    @Operation(summary = "Batch fetch prices for multiple symbols")
    public ResponseEntity<Map<String, BigDecimal>> getBatchPrices(@RequestBody List<String> symbols) {
        return ResponseEntity.ok(priceService.getBatchPrices(symbols));
    }

    @PostMapping("/refresh/{symbol}")
    @Operation(summary = "Force-refresh a symbol's price from Finnhub (bypasses Redis cache)")
    public ResponseEntity<PriceResponseDto> forceRefresh(@PathVariable String symbol) {
        return ResponseEntity.ok(priceService.forceRefresh(symbol));
    }

    @GetMapping("/{symbol}/quote")
    @Operation(summary = "Full Finnhub quote data (open, high, low, previous close)")
    public ResponseEntity<Map> getFullQuote(@PathVariable String symbol) {
        String url = finnhubBaseUrl + "/quote?symbol=" + symbol.toUpperCase() + "&token=" + finnhubApiKey;
        Map response = restTemplate.getForObject(url, Map.class);
        return ResponseEntity.ok(response != null ? response : Map.of("error", "no data"));
    }

    @GetMapping("/{symbol}/candle")
    @Operation(summary = "Intraday stock candle data from Finnhub (1-day, 1-min resolution)")
    public ResponseEntity<Map> getCandle(@PathVariable String symbol) {
        long now = System.currentTimeMillis() / 1000;
        long from = now - 86400; // last 24h
        String url = finnhubBaseUrl + "/stock/candle?symbol=" + symbol.toUpperCase()
                + "&resolution=1&from=" + from + "&to=" + now + "&token=" + finnhubApiKey;
        Map response = restTemplate.getForObject(url, Map.class);
        return ResponseEntity.ok(response != null ? response : Map.of("error", "no data"));
    }

    @GetMapping("/{symbol}/profile")
    @Operation(summary = "Company profile from Finnhub (name, exchange, sector, market cap, logo)")
    public ResponseEntity<Map> getCompanyProfile(@PathVariable String symbol) {
        String url = finnhubBaseUrl + "/stock/profile2?symbol=" + symbol.toUpperCase() + "&token=" + finnhubApiKey;
        Map response = restTemplate.getForObject(url, Map.class);
        return ResponseEntity.ok(response != null ? response : Map.of("error", "no data"));
    }

    @GetMapping("/{symbol}/news")
    @Operation(summary = "Latest company news from Finnhub")
    public ResponseEntity<Object> getCompanyNews(@PathVariable String symbol) {
        long now = System.currentTimeMillis() / 1000;
        long from = now - 7 * 86400; // last 7 days
        String fromDate = java.time.LocalDate.now().minusDays(7).toString();
        String toDate = java.time.LocalDate.now().toString();
        String url = finnhubBaseUrl + "/company-news?symbol=" + symbol.toUpperCase()
                + "&from=" + fromDate + "&to=" + toDate + "&token=" + finnhubApiKey;
        Object response = restTemplate.getForObject(url, Object.class);
        return ResponseEntity.ok(response != null ? response : List.of());
    }

    @GetMapping("/market/status")
    @Operation(summary = "Check US market open/close status from Finnhub")
    public ResponseEntity<Map> getMarketStatus() {
        String url = finnhubBaseUrl + "/stock/market-status?exchange=US&token=" + finnhubApiKey;
        Map response = restTemplate.getForObject(url, Map.class);
        return ResponseEntity.ok(response != null ? response : Map.of("error", "no data"));
    }
}
