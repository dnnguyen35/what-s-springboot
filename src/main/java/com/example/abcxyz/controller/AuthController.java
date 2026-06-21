package com.example.abcxyz.controller;

import com.example.abcxyz.dto.request.LoginRequest;
import com.example.abcxyz.dto.request.LogoutRequest;
import com.example.abcxyz.dto.request.RefreshTokenRequest;
import com.example.abcxyz.dto.request.RegisterRequest;
import com.example.abcxyz.dto.response.ApiResponse;
import com.example.abcxyz.dto.response.AuthResponse;
import com.example.abcxyz.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody @Valid RegisterRequest registerRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(201, "Register successfully",
                this.authService.register(registerRequest)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody @Valid LoginRequest loginRequest) {
        return ResponseEntity.ok(ApiResponse.success(200, "Login successfully", this.authService.login(loginRequest)));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestBody @Valid RefreshTokenRequest refreshTokenRequest) {
        return ResponseEntity.ok(ApiResponse.success(200, "Refresh token successfully",
                this.authService.refreshToken(refreshTokenRequest)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestBody @Valid LogoutRequest logoutRequest) {
        return ResponseEntity.ok(ApiResponse.success(200, "Log out successfully", null));
    }

    @PostMapping("/logout-all")
    public ResponseEntity<ApiResponse<Void>> logoutAll(@RequestBody @Valid LogoutRequest logoutRequest) {
        return ResponseEntity.ok(ApiResponse.success(200, "Log out all devices successfully", null));
    }
}
