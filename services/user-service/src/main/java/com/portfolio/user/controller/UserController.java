package com.portfolio.user.controller;

import com.portfolio.user.dto.request.UpdateProfileRequestDto;
import com.portfolio.user.dto.response.UserPreferenceDto;
import com.portfolio.user.dto.response.UserProfileDto;
import com.portfolio.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User profile and preferences management")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    @Operation(summary = "Get own profile")
    public ResponseEntity<UserProfileDto> getProfile(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(userService.getProfile(userId));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update profile")
    public ResponseEntity<UserProfileDto> updateProfile(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody UpdateProfileRequestDto request) {
        return ResponseEntity.ok(userService.updateProfile(userId, request));
    }

    @GetMapping("/preferences")
    @Operation(summary = "Get notification preferences")
    public ResponseEntity<UserPreferenceDto> getPreferences(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(userService.getPreferences(userId));
    }

    @PutMapping("/preferences")
    @Operation(summary = "Update notification preferences")
    public ResponseEntity<UserPreferenceDto> updatePreferences(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody UserPreferenceDto request) {
        return ResponseEntity.ok(userService.updatePreferences(userId, request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID (internal Feign call)")
    public ResponseEntity<UserProfileDto> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getProfile(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete user (ADMIN)")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.softDeleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
