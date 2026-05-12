package com.portfolio.pricefetcher.messaging;

import com.portfolio.pricefetcher.dto.response.PriceResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class PriceEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String priceUpdatedKey;

    public PriceEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${rabbitmq.exchange}") String exchange,
            @Value("${rabbitmq.routing-key.price-updated}") String priceUpdatedKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.priceUpdatedKey = priceUpdatedKey;
    }

    public void publishPriceUpdated(PriceResponseDto dto) {
        Map<String, Object> event = new HashMap<>();
        event.put("symbol", dto.getSymbol());
        event.put("currentPrice", dto.getPrice());
        event.put("previousPrice", dto.getPreviousPrice());
        event.put("changePercent", dto.getChangePercent());
        event.put("updatedAt", dto.getUpdatedAt() != null ? dto.getUpdatedAt().toString() : null);

        try {
            rabbitTemplate.convertAndSend(exchange, priceUpdatedKey, event);
            log.debug("Published PriceUpdated event for symbol={}", dto.getSymbol());
        } catch (Exception e) {
            log.error("Failed to publish PriceUpdated for {}: {}", dto.getSymbol(), e.getMessage());
        }
    }
}
