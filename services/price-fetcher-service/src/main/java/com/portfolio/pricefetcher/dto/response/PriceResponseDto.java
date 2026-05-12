package com.portfolio.pricefetcher.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PriceResponseDto {
    private String symbol;
    private BigDecimal price;
    private BigDecimal previousPrice;
    private BigDecimal changePercent;
    private String source;
    private LocalDateTime updatedAt;
}
