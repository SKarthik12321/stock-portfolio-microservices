package com.portfolio.reportservice.feign;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class PortfolioFeignClientFallback implements PortfolioFeignClient {

    @Override
    public Map<String, Object> getPortfolioSummary(Long id, Long userId) {
        log.warn("Portfolio service unavailable. Cannot fetch summary for portfolioId={}", id);
        return Collections.emptyMap();
    }

    @Override
    public List<Map<String, Object>> getHoldings(Long id, Long userId) {
        log.warn("Portfolio service unavailable. Cannot fetch holdings for portfolioId={}", id);
        return Collections.emptyList();
    }
}
