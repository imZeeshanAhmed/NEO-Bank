package com.infosys.neobank.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infosys.neobank.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * JwtUtil — Pure Java JWT implementation using HMAC-SHA256.
 * No external JWT library required.
 * BR-04: tokens carry userId, email, role claims; expiry is mandatory (24 hours).
 */
@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);
    private static final String ALGORITHM = "HmacSHA256";

    @Value("${neobank.jwt.secret}")
    private String jwtSecret;

    @Value("${neobank.jwt.expiration-ms}")
    private long jwtExpirationMs;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String generateToken(User user) {
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        long now = System.currentTimeMillis();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", user.getEmail());
        payload.put("userId", user.getId());
        payload.put("email", user.getEmail());
        payload.put("role", user.getRole().name());
        payload.put("iat", now / 1000);
        payload.put("exp", (now + jwtExpirationMs) / 1000);

        try {
            String headerBase64 = base64UrlEncode(objectMapper.writeValueAsBytes(header));
            String payloadBase64 = base64UrlEncode(objectMapper.writeValueAsBytes(payload));
            String content = headerBase64 + "." + payloadBase64;
            String signature = sign(content);
            return content + "." + signature;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate JWT", e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> extractAllClaims(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) throw new IllegalArgumentException("Invalid JWT format");
            String payloadJson = new String(base64UrlDecode(parts[1]), StandardCharsets.UTF_8);
            return objectMapper.readValue(payloadJson, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse JWT claims", e);
        }
    }

    public String extractEmail(String token) {
        return (String) extractAllClaims(token).get("sub");
    }

    public Long extractUserId(String token) {
        Object userId = extractAllClaims(token).get("userId");
        if (userId instanceof Integer) return ((Integer) userId).longValue();
        if (userId instanceof Long) return (Long) userId;
        return Long.parseLong(userId.toString());
    }

    public String extractRole(String token) {
        return (String) extractAllClaims(token).get("role");
    }

    public Date extractExpiration(String token) {
        Object exp = extractAllClaims(token).get("exp");
        long expSeconds;
        if (exp instanceof Integer) expSeconds = ((Integer) exp).longValue();
        else if (exp instanceof Long) expSeconds = (Long) exp;
        else expSeconds = Long.parseLong(exp.toString());
        return new Date(expSeconds * 1000);
    }

    public boolean validateToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;

            String content = parts[0] + "." + parts[1];
            String expectedSignature = sign(content);
            if (!expectedSignature.equals(parts[2])) {
                log.warn("JWT signature validation failed");
                return false;
            }

            Date expiration = extractExpiration(token);
            if (expiration.before(new Date())) {
                log.warn("JWT token is expired");
                return false;
            }
            return true;
        } catch (Exception ex) {
            log.warn("JWT validation error: {}", ex.getMessage());
            return false;
        }
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            SecretKeySpec key = new SecretKeySpec(
                    jwtSecret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            mac.init(key);
            byte[] signature = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return base64UrlEncode(signature);
        } catch (Exception e) {
            throw new RuntimeException("Failed to sign JWT", e);
        }
    }

    private String base64UrlEncode(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    private byte[] base64UrlDecode(String data) {
        return Base64.getUrlDecoder().decode(data);
    }
}
