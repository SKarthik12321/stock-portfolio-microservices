package com.portfolio.notification.messaging.consumer;

import com.portfolio.notification.entity.NotificationLog;
import com.portfolio.notification.repository.NotificationLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component @Slf4j
public class NotificationConsumer {
    private final NotificationLogRepository notificationLogRepository;
    private final JavaMailSender mailSender;

    public NotificationConsumer(NotificationLogRepository repo, JavaMailSender mailSender) {
        this.notificationLogRepository = repo; this.mailSender = mailSender;
    }

    @RabbitListener(queues = "notification.queue")
    public void handleEvent(Map<String, Object> event) {
        log.info("Received event: {}", event);
        String eventType = determineEventType(event);
        String email = (String) event.getOrDefault("email", "");
        Long userId = event.containsKey("userId") ? Long.valueOf(event.get("userId").toString()) : 0L;
        String subject = buildSubject(eventType, event);
        String body = buildBody(eventType, event);
        try {
            if (email != null && !email.isBlank()) { sendEmail(email, subject, body); log.info("Email sent to {}", email); }
            else log.warn("No email in event type={}", eventType);
        } catch (Exception e) { log.error("Email failed: {}", e.getMessage()); }
        notificationLogRepository.save(NotificationLog.builder()
                .userId(userId).recipientEmail(email).eventType(eventType)
                .message(body).status("SENT").isRead(false).build());
    }

    private String determineEventType(Map<String, Object> event) {
        if (event.containsKey("fullName") && event.containsKey("registeredAt")) return "USER_REGISTERED";
        if (event.containsKey("alertId")) return "ALERT_TRIGGERED";
        if (event.containsKey("reportDate")) return "DAILY_SUMMARY";
        return "GENERIC";
    }

    private String buildSubject(String eventType, Map<String, Object> event) {
        return switch (eventType) {
            case "USER_REGISTERED" -> "Welcome to Stock Portfolio Monitor!";
            case "ALERT_TRIGGERED" -> "Price Alert Triggered: " + event.getOrDefault("stockSymbol", "");
            case "DAILY_SUMMARY" -> "Your Daily Portfolio Summary";
            default -> "Stock Portfolio Notification";
        };
    }

    private String buildBody(String eventType, Map<String, Object> event) {
        return switch (eventType) {
            case "USER_REGISTERED" -> String.format("""
Hi %s,

Welcome to Stock Portfolio Monitor!

Your account is ready:
  Email      : %s
  Registered : %s

What you can do:
  - Create and manage stock portfolios
  - Track real-time prices via Finnhub
  - Set price alerts (above/below target)
  - Export PDF and Excel reports

Happy investing!
-- Stock Portfolio Monitor""",
                    event.getOrDefault("fullName","Investor"),
                    event.getOrDefault("email",""),
                    event.getOrDefault("registeredAt",""));

            case "ALERT_TRIGGERED" -> String.format("""
Hi,

Your price alert has been triggered!

  Stock      : %s
  Alert Type : %s
  Condition  : %s
  Target     : $%s
  Triggered  : %s

Log in to review your portfolio and manage alerts.

-- Stock Portfolio Monitor""",
                    event.getOrDefault("stockSymbol","N/A"),
                    event.getOrDefault("alertType","PRICE_THRESHOLD"),
                    event.getOrDefault("condition","ABOVE"),
                    event.getOrDefault("targetPrice","N/A"),
                    event.getOrDefault("triggeredAt","N/A"));

            case "DAILY_SUMMARY" -> String.format("""
Hi,

Your daily portfolio summary for %s is ready.

Log in to view holdings, gain/loss, and export your report.

-- Stock Portfolio Monitor""", event.getOrDefault("reportDate","today"));

            default -> "You have a new notification from Stock Portfolio Monitor.";
        };
    }

    private void sendEmail(String to, String subject, String body) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to); msg.setSubject(subject); msg.setText(body);
        mailSender.send(msg);
    }
}