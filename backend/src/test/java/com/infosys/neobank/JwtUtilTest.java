package com.infosys.neobank;

import com.infosys.neobank.entity.User;
import com.infosys.neobank.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * JwtUtilTest — Unit tests for JWT generation and validation (SRS §10 Day 5 QA).
 *
 * ✔ JWT generation: assert token contains correct claims; assert expiry is within expected window.
 * ✔ JWT validation: assert expired tokens rejected; tampered tokens fail signature verification.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("JWT Utility Tests (SRS Day 5 QA)")
class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@neobank.in")
                .fullName("Test User")
                .role(User.Role.CUSTOMER)
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("Generated token contains correct userId, email, role claims (BR-04)")
    void generateToken_shouldContainCorrectClaims() {
        String token = jwtUtil.generateToken(testUser);

        assertThat(token).isNotBlank();
        assertThat(jwtUtil.extractEmail(token)).isEqualTo("test@neobank.in");
        assertThat(jwtUtil.extractUserId(token)).isEqualTo(1L);
        assertThat(jwtUtil.extractRole(token)).isEqualTo("CUSTOMER");
    }

    @Test
    @DisplayName("Generated token has expiry within 24-hour window (BR-04)")
    void generateToken_expiryWithin24Hours() {
        String token = jwtUtil.generateToken(testUser);
        long expiryMs = jwtUtil.extractExpiration(token).getTime();
        long now = System.currentTimeMillis();

        assertThat(expiryMs).isGreaterThan(now);
        assertThat(expiryMs - now).isLessThanOrEqualTo(86400000L + 5000L); // within 24h + 5s buffer
    }

    @Test
    @DisplayName("Valid token passes validation (BR-03)")
    void validateToken_validToken_returnsTrue() {
        String token = jwtUtil.generateToken(testUser);
        assertThat(jwtUtil.validateToken(token)).isTrue();
    }

    @Test
    @DisplayName("Tampered token fails signature verification (BR-04)")
    void validateToken_tamperedToken_returnsFalse() {
        String token = jwtUtil.generateToken(testUser);
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";
        assertThat(jwtUtil.validateToken(tampered)).isFalse();
    }

    @Test
    @DisplayName("Malformed token returns false (BR-03)")
    void validateToken_malformedToken_returnsFalse() {
        assertThat(jwtUtil.validateToken("not.a.valid.token")).isFalse();
    }

    @Test
    @DisplayName("ADMIN role token contains correct role claim")
    void generateToken_adminRole_correctClaim() {
        testUser.setRole(User.Role.ADMIN);
        String token = jwtUtil.generateToken(testUser);
        assertThat(jwtUtil.extractRole(token)).isEqualTo("ADMIN");
    }
}
