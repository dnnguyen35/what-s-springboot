package com.example.abcxyz.service;

import com.example.abcxyz.dto.request.LoginRequest;
import com.example.abcxyz.dto.request.LogoutRequest;
import com.example.abcxyz.dto.request.RefreshTokenRequest;
import com.example.abcxyz.dto.request.RegisterRequest;
import com.example.abcxyz.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest registerRequest);

    AuthResponse login(LoginRequest loginRequest);

    AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest);

    void logout(LogoutRequest logoutRequest);

    void logoutAll(LogoutRequest logoutRequest);
}
