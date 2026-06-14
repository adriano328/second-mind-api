package com.group.secondmind.service;

import com.group.secondmind.dto.AuthResponse;
import com.group.secondmind.dto.UserResponse;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.model.RefreshToken;
import com.group.secondmind.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long accessTokenMinutes;
    private final long refreshTokenHours;
    private final long rememberMeDays;

    public TokenService(
            JwtEncoder jwtEncoder,
            RefreshTokenRepository refreshTokenRepository,
            @Value("${app.security.access-token-minutes:15}") long accessTokenMinutes,
            @Value("${app.security.refresh-token-hours:24}") long refreshTokenHours,
            @Value("${app.security.remember-me-days:30}") long rememberMeDays) {
        this.jwtEncoder = jwtEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
        this.accessTokenMinutes = accessTokenMinutes;
        this.refreshTokenHours = refreshTokenHours;
        this.rememberMeDays = rememberMeDays;
    }

    @Transactional
    public AuthResponse issuePair(AppUser user, boolean rememberMe) {
        String accessToken = issueAccessToken(user);
        String rawRefreshToken = newRefreshToken();
        Instant refreshExpiry = rememberMe
                ? Instant.now().plus(rememberMeDays, ChronoUnit.DAYS)
                : Instant.now().plus(refreshTokenHours, ChronoUnit.HOURS);
        refreshTokenRepository.save(new RefreshToken(user, hash(rawRefreshToken), refreshExpiry));

        return new AuthResponse(
                accessToken,
                rawRefreshToken,
                "Bearer",
                Duration.ofMinutes(accessTokenMinutes).toSeconds(),
                UserResponse.from(user)
        );
    }

    public String issueAccessToken(AppUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("secondmind-api")
                .issuedAt(now)
                .expiresAt(now.plus(accessTokenMinutes, ChronoUnit.MINUTES))
                .subject(user.getEmail())
                .claim("uid", user.getId())
                .claim("name", user.getName())
                .claim("scope", "app")
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Transactional
    public AuthResponse refresh(String rawToken) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Refresh token inválido"));
        if (!token.isActive()) {
            throw new IllegalArgumentException("Refresh token expirado ou revogado");
        }
        token.revoke();
        return issuePair(token.getUser(), token.getExpiresAt().isAfter(Instant.now().plus(refreshTokenHours, ChronoUnit.HOURS)));
    }

    @Transactional
    public void revoke(String rawToken) {
        refreshTokenRepository.findByTokenHash(hash(rawToken)).ifPresent(RefreshToken::revoke);
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 indisponível", exception);
        }
    }
}
