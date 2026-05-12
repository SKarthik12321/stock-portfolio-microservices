package com.portfolio.reportservice.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Publishes a DailySummaryReady event every day at 8 PM.
 * Notification Service consumes it and emails the user their daily portfolio PDF.
 */
@Component
@Slf4j
public class DailySummaryScheduler {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String dailySummaryRoutingKey;

    public DailySummaryScheduler(
            RabbitTemplate rabbitTemplate,
            @Value("${rabbitmq.exchange}") String exchange,
            @Value("${rabbitmq.routing-key.daily-summary-ready}") String dailySummaryRoutingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.dailySummaryRoutingKey = dailySummaryRoutingKey;
    }

    // Runs every day at 20:00 (8 PM)
    @Scheduled(cron = "0 0 20 * * *")
    public void publishDailySummary() {
        log.info("Publishing DailySummaryReady event at {}", LocalDateTime.now());

        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "DAILY_SUMMARY");
        event.put("reportDate", LocalDate.now().toString());
        event.put("publishedAt", LocalDateTime.now().toString());

        try {
            rabbitTemplate.convertAndSend(exchange, dailySummaryRoutingKey, event);
            log.info("DailySummaryReady event published successfully");
        } catch (Exception e) {
            log.error("Failed to publish DailySummaryReady: {}", e.getMessage());
        }
    }
}
