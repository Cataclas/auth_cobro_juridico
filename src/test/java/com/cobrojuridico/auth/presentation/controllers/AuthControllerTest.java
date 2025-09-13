package com.cobrojuridico.auth.presentation.controllers;

import com.cobrojuridico.auth.application.dtos.LoginRequest;
import com.cobrojuridico.auth.application.dtos.LoginResponse;
import com.cobrojuridico.auth.application.usecases.*;
import com.cobrojuridico.auth.infrastructure.config.SecurityUtils;
import com.cobrojuridico.auth.presentation.dtos.ChangePasswordRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LoginUseCase loginUseCase;
    @MockBean
    private ChangePasswordUseCase changePasswordUseCase;
    @MockBean
    private ForgotPasswordUseCase forgotPasswordUseCase;
    @MockBean
    private ResetPasswordUseCase resetPasswordUseCase;
    @MockBean
    private ValidateTokenUseCase validateTokenUseCase;
    @MockBean
    private RefreshTokenUseCase refreshTokenUseCase;
    @MockBean
    private SecurityUtils securityUtils;

    @Test
    void login_ValidCredentials_ReturnsSuccess() throws Exception {
        LoginRequest request = new LoginRequest("user@test.com", "password123");
        LoginResponse response = new LoginResponse("access-token", "refresh-token", 
                "user123", "user@test.com", "Test User", false, List.of("USER"), List.of());

        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("access-token"));
    }

    @Test
    void login_InvalidCredentials_ReturnsError() throws Exception {
        LoginRequest request = new LoginRequest("user@test.com", "wrongpassword");

        when(loginUseCase.execute(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Credenciales inválidas"));

        mockMvc.perform(post("/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("Credenciales inválidas"));
    }

    @Test
    @WithMockUser
    void changePassword_ValidRequest_ReturnsSuccess() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest("oldPass", "newPass123!");

        when(securityUtils.getCurrentUserId()).thenReturn("user123");

        mockMvc.perform(post("/auth/change-password")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void forgotPassword_ValidEmail_ReturnsSuccess() throws Exception {
        mockMvc.perform(post("/auth/forgot-password")
                .with(csrf())
                .param("email", "user@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser
    void validateToken_ValidToken_ReturnsTrue() throws Exception {
        when(validateTokenUseCase.execute(anyString())).thenReturn(true);

        mockMvc.perform(get("/auth/validate")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @WithMockUser
    void getPermissions_AuthenticatedUser_ReturnsUserInfo() throws Exception {
        when(securityUtils.getCurrentUserId()).thenReturn("user123");
        when(securityUtils.getCurrentUserEmail()).thenReturn("user@test.com");
        when(securityUtils.getCurrentUserRoles()).thenReturn(List.of("USER"));
        when(securityUtils.getCurrentUserPermissions()).thenReturn(List.of("users:read"));

        mockMvc.perform(get("/auth/permissions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.userId").value("user123"));
    }
}