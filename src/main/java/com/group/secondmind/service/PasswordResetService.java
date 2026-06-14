package com.group.secondmind.service;

import com.group.secondmind.model.AppUser;
import com.group.secondmind.model.PasswordResetToken;
import com.group.secondmind.repository.AppUserRepository;
import com.group.secondmind.repository.PasswordResetTokenRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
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

@Service
public class PasswordResetService {

    private final AppUserRepository userRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetNotifier notifier;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(AppUserRepository userRepository,
                                PasswordResetTokenRepository resetTokenRepository,
                                PasswordEncoder passwordEncoder,
                                PasswordResetNotifier notifier) {
        this.userRepository = userRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.notifier = notifier;
    }

    @Transactional
    public void request(String email) {
        userRepository.findByEmailIgnoreCase(email).filter(AppUser::hasLocalPassword).ifPresent(user -> {
            String rawToken = newToken();
            resetTokenRepository.save(new PasswordResetToken(
                    user,
                    hash(rawToken),
                    Instant.now().plus(30, ChronoUnit.MINUTES)
            ));
            notifier.sendResetLink(user.getEmail(), rawToken);
        });
    }

    @Transactional
    public void reset(String rawToken, String newPassword) {
        PasswordResetToken token = resetTokenRepository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Token de recuperação inválido"));
        if (!token.isValid()) {
            throw new IllegalArgumentException("Token de recuperação expirado ou já utilizado");
        }
        token.getUser().changePassword(passwordEncoder.encode(newPassword));
        token.markUsed();
    }

    private String newToken() {
        byte[] bytes = new byte[48];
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
