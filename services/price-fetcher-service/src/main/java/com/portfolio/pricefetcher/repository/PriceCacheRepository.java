package com.portfolio.pricefetcher.repository;

import com.portfolio.pricefetcher.entity.PriceCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PriceCacheRepository extends JpaRepository<PriceCache, Long> {
    Optional<PriceCache> findBySymbol(String symbol);
}
