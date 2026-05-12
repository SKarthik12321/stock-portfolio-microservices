package com.portfolio.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Builder.Default
    private Boolean emailNotifications = true;

    @Builder.Default
    private Boolean priceAlertEmail = true;

    @Builder.Default
    private Boolean dailySummaryEmail = false;

    @Builder.Default
    private String preferredCurrency = "USD";
}
