package com.portfolio.user.service;

import com.portfolio.user.dto.request.UpdateProfileRequestDto;
import com.portfolio.user.dto.response.UserPreferenceDto;
import com.portfolio.user.dto.response.UserProfileDto;

public interface UserService {
    UserProfileDto getProfile(Long userId);
    UserProfileDto updateProfile(Long userId, UpdateProfileRequestDto request);
    UserPreferenceDto getPreferences(Long userId);
    UserPreferenceDto updatePreferences(Long userId, UserPreferenceDto request);
    void softDeleteUser(Long userId);
}
