package com.portfolio.auth.service.impl;

import com.portfolio.auth.dto.request.LoginRequestDto;
import com.portfolio.auth.dto.request.RefreshTokenRequestDto;
import com.portfolio.auth.dto.request.RegisterRequestDto;
import com.portfolio.auth.dto.response.AuthResponseDto;
import com.portfolio.auth.entity.RefreshToken;
import com.portfolio.auth.entity.Role;
import com.portfolio.auth.entity.User;
import com.portfolio.auth.enums.AuthProvider;
import com.portfolio.auth.enums.RoleEnum;
import com.portfolio.auth.exception.custom.AuthException;
import com.portfolio.auth.messaging.UserEventPublisher;
import com.portfolio.auth.repository.RefreshTokenRepository;
import com.portfolio.auth.repository.RoleRepository;
import com.portfolio.auth.repository.UserRepository;
import com.portfolio.auth.service.AuthService;
import com.portfolio.auth.service.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserEventPublisher eventPublisher;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            UserEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public AuthResponseDto register(RegisterRequestDto request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AuthException("Email already registered: " + request.getEmail());
        }

        Role userRole = roleRepository.findByName(RoleEnum.ROLE_USER)
                .orElseGet(() -> roleRepository.save(Role.builder().name(RoleEnum.ROLE_USER).build()));

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .provider(AuthProvider.LOCAL)
                .roles(Set.of(userRole))
                .isActive(true)
                .build();

        user = userRepository.save(user);
        log.info("New user registered: {}", user.getEmail());

        // Publish event to RabbitMQ -> notification-service sends welcome email
        eventPublisher.publishUserRegistered(user);

        return buildAuthResponse(user);
    }

    @Override
    @Transactional
    public AuthResponseDto login(LoginRequestDto request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AuthException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AuthException("Invalid email or password");
        }

        if (!user.getIsActive()) {
            throw new AuthException("Account is deactivated");
        }

        return buildAuthResponse(user);
    }

    @Override
    @Transactional
    public AuthResponseDto refreshToken(RefreshTokenRequestDto request) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new AuthException("Invalid refresh token"));

        if (storedToken.getIsRevoked() || storedToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new AuthException("Refresh token is expired or revoked");
        }

        User user = userRepository.findById(storedToken.getUserId())
                .orElseThrow(() -> new AuthException("User not found"));

        storedToken.setIsRevoked(true);
        refreshTokenRepository.save(storedToken);

        return buildAuthResponse(user);
    }

    @Override
    @Transactional
    public void logout(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String userId = jwtService.extractUserId(token);
            refreshTokenRepository.deleteByUserId(Long.parseLong(userId));
            log.info("User {} logged out", userId);
        }
    }

    @Override
    public User getCurrentUser(String authHeader) {
        String token = authHeader.substring(7);
        String userId = jwtService.extractUserId(token);
        return userRepository.findById(Long.parseLong(userId))
                .orElseThrow(() -> new AuthException("User not found"));
    }

    private AuthResponseDto buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenStr = jwtService.generateRefreshToken(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(user.getId())
                .token(refreshTokenStr)
                .expiryDate(LocalDateTime.now().plusSeconds(jwtService.getRefreshExpirationMs() / 1000))
                .isRevoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        List<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());

        return AuthResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenStr)
                .tokenType("Bearer")
                .expiresIn(900L)
                .userId(user.getId())
                .email(user.getEmail())
                .roles(roles)
                .build();
    }
}
