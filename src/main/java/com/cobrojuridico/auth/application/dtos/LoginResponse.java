package com.cobrojuridico.auth.application.dtos;

import java.util.List;

/**
 * DTO para respuesta de login.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
public class LoginResponse {

    private String accessToken;
    private String refreshToken;
    private String userId;
    private String email;
    private String fullName;
    private boolean firstAccess;
    private List<String> roles;
    private List<String> permissions;

    public LoginResponse() {}

    public LoginResponse(String accessToken, String refreshToken, String userId, String email, 
                        String fullName, boolean firstAccess, List<String> roles, List<String> permissions) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.firstAccess = firstAccess;
        this.roles = roles;
        this.permissions = permissions;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public boolean isFirstAccess() {
        return firstAccess;
    }

    public void setFirstAccess(boolean firstAccess) {
        this.firstAccess = firstAccess;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }
}