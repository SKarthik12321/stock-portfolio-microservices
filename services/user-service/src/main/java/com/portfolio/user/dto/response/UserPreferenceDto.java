package com.portfolio.user.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserPreferenceDto {
    private Boolean emailNotifications;
    private Boolean priceAlertEmail;
    private Boolean dailySummaryEmail;
    private String preferredCurrency;
}
