package com.infosys.neobank.service;

import com.infosys.neobank.dto.*;
import com.infosys.neobank.entity.User;
import com.infosys.neobank.exception.EmailAlreadyExistsException;
import com.infosys.neobank.repository.UserRepository;
import com.infosys.neobank.security.JwtUtil;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthService — registration and login logic (SRS §6.2, §6.3).
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil) {
        this.userRepository      = userRepository;
        this.passwordEncoder     = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil             = jwtUtil;
    }

    // ------------------------------------------------------------------ //
    //  Registration (SRS §2.1.1)
    // ------------------------------------------------------------------ //

    /**
     * BR-01 FR-1: uniqueness check → BCrypt hash → save → return DTO (no password).
     */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        // BR-01: duplicate email check → HTTP 409
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Email address already registered: " + request.getEmail());
        }

        // BR-06: BCrypt hash — plain-text NEVER stored
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.CUSTOMER)
                .isActive(true)
                .build();

        User saved = userRepository.save(user);
        return toUserResponse(saved);
    }

    // ------------------------------------------------------------------ //
    //  Login (SRS §2.1.2)
    // ------------------------------------------------------------------ //

    /**
     * BR-05 FR-1: inactive user → 403 (DisabledException via AuthenticationManager).
     * Invalid credentials → 401 (BadCredentialsException).
     * On success: JWT carrying userId, email, role, expiry (BR-04).
     */
    public AuthResponse login(LoginRequest request) {
        // Spring Security will throw DisabledException (403) or BadCredentialsException (401)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()));

        // DisabledException is thrown by Spring Security if account is disabled
        // We additionally check is_active for our custom logic
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.getIsActive()) {
            throw new DisabledException("Account is inactive. Please contact support.");
        }

        String token = jwtUtil.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .expiresIn(86400000L)
                .build();
    }

    // ------------------------------------------------------------------ //
    //  Mapper
    // ------------------------------------------------------------------ //

    public static UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
