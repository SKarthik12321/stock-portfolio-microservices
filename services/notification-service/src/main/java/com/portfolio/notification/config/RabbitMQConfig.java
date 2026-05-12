package com.portfolio.notification.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String NOTIFICATION_QUEUE = "notification.queue";
    public static final String NOTIFICATION_DLQ   = "notification.dlq";
    public static final String PORTFOLIO_EXCHANGE  = "portfolio.exchange";
    public static final String DLX_EXCHANGE        = "portfolio.dlx";

    @Bean
    public TopicExchange portfolioExchange() {
        return new TopicExchange(PORTFOLIO_EXCHANGE);
    }

    @Bean
    public TopicExchange deadLetterExchange() {
        return new TopicExchange(DLX_EXCHANGE);
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(NOTIFICATION_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue notificationDlq() {
        return QueueBuilder.durable(NOTIFICATION_DLQ).build();
    }

    @Bean
    public Binding userRegisteredBinding(Queue notificationQueue, TopicExchange portfolioExchange) {
        return BindingBuilder.bind(notificationQueue).to(portfolioExchange).with("user.registered");
    }

    @Bean
    public Binding alertTriggeredBinding(Queue notificationQueue, TopicExchange portfolioExchange) {
        return BindingBuilder.bind(notificationQueue).to(portfolioExchange).with("alert.triggered");
    }

    @Bean
    public Binding dailySummaryBinding(Queue notificationQueue, TopicExchange portfolioExchange) {
        return BindingBuilder.bind(notificationQueue).to(portfolioExchange).with("report.daily_summary");
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
