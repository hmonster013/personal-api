package com.example.personalapi.controller;

import com.example.personalapi.dto.ApiResponse;
import com.example.personalapi.dto.request.ChangePasswordRequest;
import com.example.personalapi.dto.request.LoginRequest;
import com.example.personalapi.dto.request.RegisterRequest;
import com.example.personalapi.dto.request.RefreshTokenRequest;
import com.example.personalapi.dto.response.AuthResponse;
import com.example.personalapi.dto.response.UserDto;
import com.example.personalapi.service.AuthService;
import com.example.personalapi.utils.ResponseUtil;
import com.example.personalapi.utils.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.API + ApiPaths.V1 + ApiPaths.AUTH)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication and authorization endpoints")
public class AuthController {

    private final AuthService authService;

    @PostMapping(ApiPaths.LOGIN)
    @Operation(summary = "User login", description = "Authenticate user and return JWT tokens")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse authResponse = authService.login(request);
            log.info("User login successful: {}", request.getUsernameOrEmail());
            return ResponseUtil.success(authResponse, "Login successful");

        } catch (Exception ex) {
            log.error("Login attempt failed for user: {} - Error: {}", request.getUsernameOrEmail(), ex.getMessage(), ex);
            return ResponseUtil.unauthorized("Invalid username/email or password");
        }
    }
    
    @PostMapping(ApiPaths.REGISTER)
    @Operation(summary = "User registration", description = "Register a new user account")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        try {
            AuthResponse authResponse = authService.register(request);
            log.info("User registration successful: {}", request.getUsername());
            return ResponseUtil.created(authResponse, "Registration successful");
            
        } catch (Exception ex) {
            log.error("Registration failed for user: {}", request.getUsername(), ex);
            return ResponseUtil.badRequest(ex.getMessage());
        }
    }
    
    @PostMapping(ApiPaths.REFRESH)
    @Operation(summary = "Refresh access token", description = "Generate new access token using refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            AuthResponse authResponse = authService.refreshToken(request);
            log.info("Token refresh successful");
            return ResponseUtil.success(authResponse, "Token refreshed successfully");
            
        } catch (Exception ex) {
            log.error("Token refresh failed", ex);
            return ResponseUtil.unauthorized("Invalid or expired refresh token");
        }
    }
    
    @GetMapping(ApiPaths.ME)
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get current user", description = "Get current authenticated user information")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser() {
        try {
            UserDto user = authService.getCurrentUser();
            return ResponseUtil.success(user, "User information retrieved successfully");
            
        } catch (Exception ex) {
            log.error("Failed to get current user", ex);
            return ResponseUtil.unauthorized("User not authenticated");
        }
    }
    
    @PostMapping(ApiPaths.LOGOUT)
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "User logout", description = "Logout current user (client should discard tokens)")
    public ResponseEntity<ApiResponse<Void>> logout() {
        try {
            // In a stateless JWT implementation, logout is typically handled on the client side
            // by simply discarding the tokens. However, you could implement token blacklisting
            // or other server-side logout mechanisms here if needed.

            log.info("User logout successful");
            return ResponseUtil.success(null, "Logout successful");

        } catch (Exception ex) {
            log.error("Logout failed", ex);
            return ResponseUtil.internalServerError("Logout failed");
        }
    }

    @PostMapping(ApiPaths.CHANGE_PASSWORD)
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Change password", description = "Change current user's password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        try {
            authService.changePassword(request);
            log.info("Password changed successfully");
            return ResponseUtil.success(null, "Password changed successfully");

        } catch (Exception ex) {
            log.error("Password change failed", ex);
            return ResponseUtil.badRequest(ex.getMessage());
        }
    }
}
