package com.portfolio.pricefetcher.scheduler;

import com.portfolio.pricefetcher.service.PriceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PriceRefreshScheduler {

    private final PriceService priceService;

    public PriceRefreshScheduler(PriceService priceService) {
        this.priceService = priceService;
    }

    @Scheduled(fixedDelayString = "${price.fetch.interval:300000}")
    public void refreshAllActivePrices() {
        log.info("Triggering scheduled price refresh...");
        priceService.refreshAllActivePrices();
    }
}
