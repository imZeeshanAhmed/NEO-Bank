package com.infosys.neobank.service;

import com.infosys.neobank.dto.UpdateProfileRequest;
import com.infosys.neobank.dto.UserResponse;
import com.infosys.neobank.entity.User;
import com.infosys.neobank.exception.ResourceNotFoundException;
import com.infosys.neobank.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * UserService — profile management and admin user listing (SRS §2.1.4, §6.4).
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** GET /api/users/me — fetch authenticated user's profile */
    public UserResponse getMyProfile(Long userId) {
        User user = findUserById(userId);
        return AuthService.toUserResponse(user);
    }

    /** PUT /api/users/me — update editable fields */
    @Transactional
    public UserResponse updateMyProfile(Long userId, UpdateProfileRequest request) {
        User user = findUserById(userId);
        user.setFullName(request.getFullName());
        User saved = userRepository.save(user);
        return AuthService.toUserResponse(saved);
    }

    /** GET /api/admin/users — ADMIN only (SRS §7, §6.4) */
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(AuthService::toUserResponse)
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ //
    //  Helper
    // ------------------------------------------------------------------ //

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}
