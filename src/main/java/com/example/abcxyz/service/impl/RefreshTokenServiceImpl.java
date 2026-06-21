package com.example.abcxyz.service.impl;

import com.example.abcxyz.entity.RefreshToken;
import com.example.abcxyz.entity.User;
import com.example.abcxyz.exception.AppException;
import com.example.abcxyz.exception.ErrorCode;
import com.example.abcxyz.repository.RefreshTokenRepository;
import com.example.abcxyz.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-token-live-days}")
    private long refreshTokenLiveDays;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    @Override
    public String createRefreshToken(User user) {
        String randomRefreshToken = this.generateRandomRefreshToken();
        String hashRandomRefreshToken = this.hashRefreshToken(randomRefreshToken);

        Instant now = Instant.now();
        Instant expireTime = now.plus(this.refreshTokenLiveDays, ChronoUnit.DAYS);


        RefreshToken newRefreshToken = RefreshToken.builder()
                .tokenHash(hashRandomRefreshToken)
                .revoked(false)
                .createdAt(now)
                .expiresAt(expireTime)
                .user(user)
                .build();

        this.refreshTokenRepository.save(newRefreshToken);

        return randomRefreshToken;
    }

    @Transactional
    @Override
    public RefreshToken verifyRefreshToken(String refreshToken) {
        String hashRefreshToken = this.hashRefreshToken(refreshToken);

        RefreshToken validRefreshToken = this.refreshTokenRepository.findByTokenHash(hashRefreshToken)
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_REFRESHTOKEN));

        if (validRefreshToken.isRevoked()) {
            throw new AppException(ErrorCode.EXPIRED_REFRESHTOKEN);
        }

        if (validRefreshToken.getExpiresAt().isBefore(Instant.now())) {
            validRefreshToken.setRevoked(true);
            validRefreshToken.setRevokedAt(Instant.now());
            this.refreshTokenRepository.save(validRefreshToken);

            throw new AppException(ErrorCode.EXPIRED_REFRESHTOKEN);
        }

        return validRefreshToken;
    }

    @Transactional
    @Override
    public String rotateRefreshToken(String oldRefreshToken) {
        RefreshToken validOldRefreshToken = this.verifyRefreshToken(oldRefreshToken);

        validOldRefreshToken.setRevoked(true);
        validOldRefreshToken.setRevokedAt(Instant.now());
        this.refreshTokenRepository.save(validOldRefreshToken);

        return createRefreshToken(validOldRefreshToken.getUser());
    }

    @Transactional
    @Override
    public void revokeRefreshToken(String refreshToken) {
        RefreshToken validRefreshToken = this.verifyRefreshToken(refreshToken);

        validRefreshToken.setRevoked(true);
        validRefreshToken.setRevokedAt(Instant.now());

        this.refreshTokenRepository.save(validRefreshToken);
    }

    @Transactional
    @Override
    public void revokeAllUserTokens(Integer userId) {
        List<RefreshToken> refreshTokens = this.refreshTokenRepository.findAllByUserIdAndRevokedFalse(userId);

        refreshTokens.forEach(refreshToken -> {
            refreshToken.setRevoked(true);
            refreshToken.setRevokedAt(Instant.now());
        });

        this.refreshTokenRepository.saveAll(refreshTokens);
    }

    private String generateRandomRefreshToken() {
        byte[] bytes = new byte[64];
        new SecureRandom().nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hashRefreshToken(String refreshToken) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] hashRefreshTokenBytes = messageDigest.digest(refreshToken.getBytes((StandardCharsets.UTF_8)));

            return HexFormat.of().formatHex(hashRefreshTokenBytes);
        } catch (NoSuchAlgorithmException exception) {
            throw new RuntimeException("Error in RefreshTokenServiceImpl(hashRefreshToken)", exception);
        }
    }
}
