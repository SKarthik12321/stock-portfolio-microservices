package com.portfolio.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_logs")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    private String recipientEmail;

    @Column(nullable = false)
    private String eventType;

    @Column(length = 1000)
    private String message;

    @Builder.Default
    private String status = "SENT";

    @Builder.Default
    private Boolean isRead = false;

    private String errorDetails;

    @CreatedDate
    private LocalDateTime createdAt;
}
