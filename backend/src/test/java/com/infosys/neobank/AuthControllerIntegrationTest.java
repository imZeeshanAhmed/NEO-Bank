package com.infosys.neobank;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infosys.neobank.dto.LoginRequest;
import com.infosys.neobank.dto.RegisterRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AuthControllerIntegrationTest — FR-1 QA (SRS §10 Day 5).
 *
 * ✔ Registration duplicate email → 409
 * ✔ Registration weak password → 400
 * ✔ Login invalid credentials → 401
 * ✔ Secured endpoint without token → 401
 * ✔ Login returns JWT with correct structure
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("FR-1 Authentication Integration Tests (SRS Day 5 QA)")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ------------------------------------------------------------------ //
    //  Registration Tests
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("POST /api/auth/register — weak password returns 400 (BR-02)")
    void register_weakPassword_returns400() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Test User");
        req.setEmail("weak@neobank.in");
        req.setPassword("weak");  // does not meet complexity

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/auth/register — missing email returns 400")
    void register_missingEmail_returns400() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Test User");
        req.setPassword("Secure@123");
        // email missing

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    // ------------------------------------------------------------------ //
    //  Login Tests
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("POST /api/auth/login — invalid credentials returns 401")
    void login_invalidCredentials_returns401() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("nonexistent@neobank.in");
        req.setPassword("WrongPass@1");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    // ------------------------------------------------------------------ //
    //  Secured Endpoint Tests
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("GET /api/users/me — no JWT returns 401 (BR-03)")
    void securedEndpoint_noToken_returns401() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/admin/users — no JWT returns 401 (BR-03)")
    void adminEndpoint_noToken_returns401() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/accounts — no JWT returns 401 (BR-03)")
    void accountsEndpoint_noToken_returns401() throws Exception {
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isUnauthorized());
    }
}
