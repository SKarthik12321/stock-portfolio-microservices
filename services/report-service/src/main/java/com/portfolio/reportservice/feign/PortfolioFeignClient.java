package com.portfolio.reportservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.Map;

@FeignClient(name = "portfolio-service", fallback = PortfolioFeignClientFallback.class)
public interface PortfolioFeignClient {

    @GetMapping("/api/portfolios/{id}/summary")
    Map<String, Object> getPortfolioSummary(@PathVariable Long id,
                                             @RequestHeader("X-User-Id") Long userId);

    @GetMapping("/api/portfolios/{id}/holdings")
    List<Map<String, Object>> getHoldings(@PathVariable Long id,
                                           @RequestHeader("X-User-Id") Long userId);
}
