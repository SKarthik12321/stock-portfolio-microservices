package com.portfolio.user.service.impl;

import com.portfolio.user.dto.request.UpdateProfileRequestDto;
import com.portfolio.user.dto.response.UserPreferenceDto;
import com.portfolio.user.dto.response.UserProfileDto;
import com.portfolio.user.entity.UserPreference;
import com.portfolio.user.entity.UserProfile;
import com.portfolio.user.exception.custom.ResourceNotFoundException;
import com.portfolio.user.repository.UserPreferenceRepository;
import com.portfolio.user.repository.UserProfileRepository;
import com.portfolio.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserProfileRepository profileRepository;
    private final UserPreferenceRepository preferenceRepository;

    public UserServiceImpl(UserProfileRepository profileRepository,
                           UserPreferenceRepository preferenceRepository) {
        this.profileRepository = profileRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @Override
    public UserProfileDto getProfile(Long userId) {
        UserProfile profile = profileRepository.findByUserIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found for userId: " + userId));
        return toProfileDto(profile);
    }

    @Override
    @Transactional
    public UserProfileDto updateProfile(Long userId, UpdateProfileRequestDto request) {
        UserProfile profile = profileRepository.findByUserIdAndIsDeletedFalse(userId)
                .orElseGet(() -> UserProfile.builder().userId(userId).build());

        if (request.getFullName() != null) profile.setFullName(request.getFullName());
        if (request.getPhone() != null) profile.setPhone(request.getPhone());
        if (request.getTimezone() != null) profile.setTimezone(request.getTimezone());
        if (request.getCurrency() != null) profile.setCurrency(request.getCurrency());

        return toProfileDto(profileRepository.save(profile));
    }

    @Override
    public UserPreferenceDto getPreferences(Long userId) {
        UserPreference pref = preferenceRepository.findByUserId(userId)
                .orElseGet(() -> UserPreference.builder().userId(userId).build());
        return toPreferenceDto(pref);
    }

    @Override
    @Transactional
    public UserPreferenceDto updatePreferences(Long userId, UserPreferenceDto request) {
        UserPreference pref = preferenceRepository.findByUserId(userId)
                .orElseGet(() -> UserPreference.builder().userId(userId).build());

        if (request.getEmailNotifications() != null) pref.setEmailNotifications(request.getEmailNotifications());
        if (request.getPriceAlertEmail() != null) pref.setPriceAlertEmail(request.getPriceAlertEmail());
        if (request.getDailySummaryEmail() != null) pref.setDailySummaryEmail(request.getDailySummaryEmail());
        if (request.getPreferredCurrency() != null) pref.setPreferredCurrency(request.getPreferredCurrency());

        return toPreferenceDto(preferenceRepository.save(pref));
    }

    @Override
    @Transactional
    public void softDeleteUser(Long userId) {
        profileRepository.findByUserId(userId).ifPresent(profile -> {
            profile.setIsDeleted(true);
            profileRepository.save(profile);
            log.info("Soft-deleted user profile for userId={}", userId);
        });
    }

    private UserProfileDto toProfileDto(UserProfile p) {
        return UserProfileDto.builder()
                .userId(p.getUserId())
                .fullName(p.getFullName())
                .email(p.getEmail())
                .phone(p.getPhone())
                .timezone(p.getTimezone())
                .currency(p.getCurrency())
                .createdAt(p.getCreatedAt())
                .build();
    }

    private UserPreferenceDto toPreferenceDto(UserPreference p) {
        return UserPreferenceDto.builder()
                .emailNotifications(p.getEmailNotifications())
                .priceAlertEmail(p.getPriceAlertEmail())
                .dailySummaryEmail(p.getDailySummaryEmail())
                .preferredCurrency(p.getPreferredCurrency())
                .build();
    }
}
