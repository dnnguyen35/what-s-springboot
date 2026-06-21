package com.example.abcxyz.service.impl;

import com.example.abcxyz.entity.User;
import com.example.abcxyz.exception.AppException;
import com.example.abcxyz.exception.ErrorCode;
import com.example.abcxyz.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JwtServiceImpl implements JwtService {

    @Value("${jwt.secret-key}")
    private String jwtSecretKey;

    @Value("${jwt.access-token-live-minutes}")
    private long accessTokenLiveMinutes;

    @Override
    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        Instant expireTime = now.plus(accessTokenLiveMinutes, ChronoUnit.MINUTES);

        List<String> roles = user.getRoles().stream().map(role -> role.getName().name()).toList();

        Map<String, Object> claims = new HashMap<>();
        claims.put("email", user.getEmail());
        claims.put("roles", roles);

        return Jwts.builder()
                .subject(user.getId().toString())
                .claims(claims)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expireTime))
                .signWith(this.getSigningKey())
                .compact();
    }

    @Override
    public Claims extractAllClaims(String accessToken) {
        try {
            return Jwts.parser()
                    .verifyWith(this.getSigningKey())
                    .build()
                    .parseSignedClaims(accessToken)
                    .getPayload();
        } catch (ExpiredJwtException exception) {
            throw new AppException(ErrorCode.EXPIRED_ACCESSTOKEN);
        } catch (JwtException exception) {
            throw new AppException(ErrorCode.INVALID_ACCESSTOKEN);
        }
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(this.jwtSecretKey);

        return Keys.hmacShaKeyFor(keyBytes);
    }
}
