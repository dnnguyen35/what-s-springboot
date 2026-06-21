package com.example.abcxyz.service.impl;

import com.example.abcxyz.dto.request.LoginRequest;
import com.example.abcxyz.dto.request.LogoutRequest;
import com.example.abcxyz.dto.request.RefreshTokenRequest;
import com.example.abcxyz.dto.request.RegisterRequest;
import com.example.abcxyz.dto.response.AuthResponse;
import com.example.abcxyz.entity.RefreshToken;
import com.example.abcxyz.entity.Role;
import com.example.abcxyz.entity.User;
import com.example.abcxyz.enums.RoleName;
import com.example.abcxyz.exception.AppException;
import com.example.abcxyz.exception.ErrorCode;
import com.example.abcxyz.repository.RoleRepository;
import com.example.abcxyz.repository.UserRepository;
import com.example.abcxyz.service.AuthService;
import com.example.abcxyz.service.JwtService;
import com.example.abcxyz.service.RefreshTokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthServiceImpl(UserRepository userRepository, RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder, JwtService jwtService,
                           RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    @Override
    public AuthResponse register(RegisterRequest registerRequest) {
        if (this.userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new AppException(ErrorCode.ALREADY_EXISTS, "Email");
        }

        Role role = this.roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "ROLE_USER"));

        User user = User.builder()
                .email(registerRequest.getEmail())
                .password(this.passwordEncoder.encode(registerRequest.getPassword()))
                .enabled(true)
                .roles(Set.of(role))
                .build();

        User savedUser = this.userRepository.save(user);

        String accessToken = this.jwtService.generateAccessToken(savedUser);
        String refreshToken = this.refreshTokenService.createRefreshToken(savedUser);

        return this.mapToAuthResponse(accessToken, refreshToken);
    }

    @Transactional
    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        User user = this.userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Email"));

        if (!this.passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.INVALID_PASSWORD);
        }

        if (!user.isEnabled()) {
            throw new AppException(ErrorCode.DISABLED_USER);
        }

        String accessToken = this.jwtService.generateAccessToken(user);
        String refreshToken = this.refreshTokenService.createRefreshToken(user);

        return this.mapToAuthResponse(accessToken, refreshToken);
    }

    @Transactional
    @Override
    public AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        RefreshToken oldRefreshToken = this.refreshTokenService.verifyRefreshToken(
                refreshTokenRequest.getRefreshToken()
        );

        User user = oldRefreshToken.getUser();

        String newRefreshToken = this.refreshTokenService.rotateRefreshToken(
                refreshTokenRequest.getRefreshToken()
        );

        String newAccessToken = this.jwtService.generateAccessToken(user);

        return this.mapToAuthResponse(newAccessToken, newRefreshToken);
    }

    @Transactional
    @Override
    public void logout(LogoutRequest logoutRequest) {
        this.refreshTokenService.revokeRefreshToken(logoutRequest.getRefreshToken());
    }

    @Transactional
    @Override
    public void logoutAll(LogoutRequest logoutRequest) {
        RefreshToken refreshToken = this.refreshTokenService.verifyRefreshToken(
                logoutRequest.getRefreshToken()
        );

        this.refreshTokenService.revokeAllUserTokens(refreshToken.getUser().getId());
    }

    private AuthResponse mapToAuthResponse(String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();
    }
}
