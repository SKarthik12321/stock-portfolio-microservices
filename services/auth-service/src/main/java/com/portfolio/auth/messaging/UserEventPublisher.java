package com.portfolio.auth.messaging;

import com.portfolio.auth.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String userRegisteredKey;

    public UserEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${rabbitmq.exchange}") String exchange,
            @Value("${rabbitmq.routing-key.user-registered}") String userRegisteredKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.userRegisteredKey = userRegisteredKey;
    }

    public void publishUserRegistered(User user) {
        Map<String, Object> event = new HashMap<>();
        event.put("userId", user.getId());
        event.put("email", user.getEmail());
        event.put("fullName", user.getFullName());
        event.put("registeredAt", LocalDateTime.now().toString());

        try {
            rabbitTemplate.convertAndSend(exchange, userRegisteredKey, event);
            log.info("Published UserRegistered event for userId={}", user.getId());
        } catch (Exception e) {
            log.error("Failed to publish UserRegistered event for userId={}: {}", user.getId(), e.getMessage());
        }
    }
}
