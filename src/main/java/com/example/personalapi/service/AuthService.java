package com.example.personalapi.service;

import com.example.personalapi.dto.request.ChangePasswordRequest;
import com.example.personalapi.dto.request.LoginRequest;
import com.example.personalapi.dto.request.RegisterRequest;
import com.example.personalapi.dto.request.RefreshTokenRequest;
import com.example.personalapi.dto.response.AuthResponse;
import com.example.personalapi.dto.response.UserDto;

public interface AuthService {
    AuthResponse login(LoginRequest request);

    AuthResponse register(RegisterRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    UserDto getCurrentUser();

    void changePassword(ChangePasswordRequest request);
}
