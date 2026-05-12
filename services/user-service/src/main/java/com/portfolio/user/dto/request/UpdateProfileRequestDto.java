package com.portfolio.user.dto.request;

import lombok.Data;

@Data
public class UpdateProfileRequestDto {
    private String fullName;
    private String phone;
    private String timezone;
    private String currency;
}
