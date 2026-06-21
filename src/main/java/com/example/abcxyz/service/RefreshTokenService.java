package com.example.abcxyz.service;

import com.example.abcxyz.entity.RefreshToken;
import com.example.abcxyz.entity.User;

public interface RefreshTokenService {

    String createRefreshToken(User user);

    RefreshToken verifyRefreshToken(String refreshToken);

    String rotateRefreshToken(String oldRefreshToken);

    void revokeRefreshToken(String refreshToken);

    void revokeAllUserTokens(Integer userId);
}
