package com.portfolio.user.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class UserProfileDto {
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String timezone;
    private String currency;
    private LocalDateTime createdAt;
}
