package com.activitymonitor.application.service;

import com.activitymonitor.domain.exception.AuthenticationException;
import com.activitymonitor.domain.model.AdminUser;
import com.activitymonitor.domain.port.in.AdminAuthUseCase;
import com.activitymonitor.domain.port.out.AdminUserPort;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * JWT tabanlı yönetici kimlik doğrulama servisi.
 * Access token (15 dk) + Refresh token (7 gün) stratejisi kullanır.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthService implements AdminAuthUseCase {

    private final AdminUserPort adminUserPort;
    private final PasswordEncoder passwordEncoder;

    @Value("${activitymonitor.jwt.secret}")
    private String jwtSecret;

    @Value("${activitymonitor.jwt.access-token-expiry-minutes:15}")
    private int accessTokenExpiryMinutes;

    @Value("${activitymonitor.jwt.refresh-token-expiry-days:7}")
    private int refreshTokenExpiryDays;

    @Override
    public TokenPair login(LoginCommand command) {
        AdminUser user = adminUserPort.findByUsername(command.username())
                .orElseThrow(() -> new AuthenticationException("Geçersiz kullanıcı adı veya şifre"));

        if (!user.isActive()) {
            throw new AuthenticationException("Hesap devre dışı");
        }

        if (!passwordEncoder.matches(command.password(), user.getPasswordHash())) {
            throw new AuthenticationException("Geçersiz kullanıcı adı veya şifre");
        }

        adminUserPort.updateLastLogin(user.getId());
        log.info("Admin girişi başarılı: {}", command.username());

        return generateTokenPair(user.getUsername(), user.getRole().name());
    }

    @Override
    public TokenPair refresh(String refreshToken) {
        try {
            Claims claims = parseToken(refreshToken);
            String username = claims.getSubject();
            String tokenType = claims.get("type", String.class);

            if (!"REFRESH".equals(tokenType)) {
                throw new AuthenticationException("Geçersiz token tipi");
            }

            AdminUser user = adminUserPort.findByUsername(username)
                    .orElseThrow(() -> new AuthenticationException("Kullanıcı bulunamadı"));

            return generateTokenPair(user.getUsername(), user.getRole().name());
        } catch (JwtException e) {
            throw new AuthenticationException("Geçersiz veya süresi dolmuş token");
        }
    }

    @Override
    public AdminUser loadByUsername(String username) {
        return adminUserPort.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException("Kullanıcı bulunamadı: " + username));
    }

    private TokenPair generateTokenPair(String username, String role) {
        SecretKey key = getSigningKey();
        Instant now = Instant.now();

        String accessToken = Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("type", "ACCESS")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTokenExpiryMinutes * 60L)))
                .signWith(key)
                .compact();

        String refreshToken = Jwts.builder()
                .subject(username)
                .claim("type", "REFRESH")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(refreshTokenExpiryDays * 86400L)))
                .signWith(key)
                .compact();

        return new TokenPair(accessToken, refreshToken, accessTokenExpiryMinutes * 60L);
    }

    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public Claims validateAndExtractClaims(String token) {
        return parseToken(token);
    }
}
