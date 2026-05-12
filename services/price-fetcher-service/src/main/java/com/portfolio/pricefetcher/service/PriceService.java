package com.portfolio.pricefetcher.service;

import com.portfolio.pricefetcher.dto.response.PriceResponseDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface PriceService {
    PriceResponseDto getCurrentPrice(String symbol);
    Map<String, BigDecimal> getBatchPrices(List<String> symbols);
    PriceResponseDto forceRefresh(String symbol);
    void refreshAllActivePrices();
}
