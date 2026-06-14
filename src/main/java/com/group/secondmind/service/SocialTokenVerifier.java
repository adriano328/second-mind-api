package com.group.secondmind.service;

import com.group.secondmind.model.AuthProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SocialTokenVerifier {

    private final Map<AuthProvider, JwtDecoder> decoders = new ConcurrentHashMap<>();
    private final boolean googleEnabled;
    private final boolean appleEnabled;
    private final String googleClientId;
    private final String appleClientId;

    public SocialTokenVerifier(
            @Value("${app.oauth.google-enabled:false}") boolean googleEnabled,
            @Value("${app.oauth.apple-enabled:false}") boolean appleEnabled,
            @Value("${app.oauth.google-client-id:}") String googleClientId,
            @Value("${app.oauth.apple-client-id:}") String appleClientId) {
        this.googleEnabled = googleEnabled;
        this.appleEnabled = appleEnabled;
        this.googleClientId = googleClientId;
        this.appleClientId = appleClientId;
    }

    public VerifiedSocialIdentity verify(AuthProvider provider, String idToken) {
        ensureEnabled(provider);
        Jwt jwt = decoders.computeIfAbsent(provider,
                        key -> JwtDecoders.fromIssuerLocation(issuerFor(key)))
                .decode(idToken);

        String expectedAudience = clientIdFor(provider);
        if (expectedAudience.isBlank() || !jwt.getAudience().contains(expectedAudience)) {
            throw new IllegalArgumentException("Token social destinado a outro aplicativo");
        }

        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("O provedor não informou um e-mail");
        }
        Object verifiedClaim = jwt.getClaims().get("email_verified");
        if (verifiedClaim != null && !Boolean.parseBoolean(verifiedClaim.toString())) {
            throw new IllegalArgumentException("O e-mail social ainda não foi verificado");
        }

        return new VerifiedSocialIdentity(jwt.getSubject(), email, jwt.getClaimAsString("name"));
    }

    private void ensureEnabled(AuthProvider provider) {
        boolean enabled = provider == AuthProvider.GOOGLE ? googleEnabled : appleEnabled;
        if (!enabled) {
            throw new IllegalStateException("Login com " + provider + " não está configurado");
        }
    }

    private String issuerFor(AuthProvider provider) {
        return provider == AuthProvider.GOOGLE
                ? "https://accounts.google.com"
                : "https://appleid.apple.com";
    }

    private String clientIdFor(AuthProvider provider) {
        return provider == AuthProvider.GOOGLE ? googleClientId : appleClientId;
    }

    public record VerifiedSocialIdentity(String subject, String email, String name) {
    }
}
