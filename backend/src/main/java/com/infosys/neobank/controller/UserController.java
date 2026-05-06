package com.infosys.neobank.controller;

import com.infosys.neobank.dto.*;
import com.infosys.neobank.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/api/users/me")
    public ResponseEntity<UserResponse> getMyProfile(Authentication authentication) {
        Long userId = extractUserId(authentication);
        return ResponseEntity.ok(userService.getMyProfile(userId));
    }

    @PutMapping("/api/users/me")
    public ResponseEntity<UserResponse> updateMyProfile(
            Authentication authentication, @RequestBody UpdateProfileRequest request) {
        Long userId = extractUserId(authentication);
        return ResponseEntity.ok(userService.updateMyProfile(userId, request));
    }

    @GetMapping("/api/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    private Long extractUserId(Authentication authentication) {
        Object credentials = authentication.getCredentials();
        if (credentials instanceof Long) return (Long) credentials;
        if (credentials instanceof Integer) return ((Integer) credentials).longValue();
        return Long.parseLong(credentials.toString());
    }
}
