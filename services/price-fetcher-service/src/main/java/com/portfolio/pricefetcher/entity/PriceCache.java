package com.portfolio.pricefetcher.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "price_cache")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceCache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String symbol;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal currentPrice;

    @Column(precision = 18, scale = 4)
    private BigDecimal previousPrice;

    private BigDecimal changePercent;

    private LocalDateTime updatedAt;
}
