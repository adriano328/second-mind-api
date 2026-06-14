package com.group.secondmind.service;

import com.group.secondmind.dto.AuthResponse;
import com.group.secondmind.dto.LoginRequest;
import com.group.secondmind.dto.RegistrationForm;
import com.group.secondmind.dto.SocialLoginRequest;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.model.SocialIdentity;
import com.group.secondmind.repository.SocialIdentityRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserService userService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final SocialTokenVerifier socialTokenVerifier;
    private final SocialIdentityRepository socialIdentityRepository;

    public AuthService(UserService userService,
                       TokenService tokenService,
                       PasswordEncoder passwordEncoder,
                       SocialTokenVerifier socialTokenVerifier,
                       SocialIdentityRepository socialIdentityRepository) {
        this.userService = userService;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
        this.socialTokenVerifier = socialTokenVerifier;
        this.socialIdentityRepository = socialIdentityRepository;
    }

    @Transactional
    public AuthResponse register(RegistrationForm form) {
        return tokenService.issuePair(userService.register(form), true);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        AppUser user = userService.findByEmail(request.email());
        if (user == null || !user.hasLocalPassword()
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("E-mail ou senha inválidos");
        }
        return tokenService.issuePair(user, request.rememberMe());
    }

    @Transactional
    public AuthResponse socialLogin(SocialLoginRequest request) {
        var verified = socialTokenVerifier.verify(request.provider(), request.idToken());
        AppUser user = socialIdentityRepository.findByProviderAndSubject(request.provider(), verified.subject())
                .map(SocialIdentity::getUser)
                .orElseGet(() -> createOrLinkSocialUser(request, verified));
        return tokenService.issuePair(user, request.rememberMe());
    }

    private AppUser createOrLinkSocialUser(
            SocialLoginRequest request,
            SocialTokenVerifier.VerifiedSocialIdentity verified) {
        AppUser user = userService.findByEmail(verified.email());
        if (user == null) {
            String displayName = firstNonBlank(request.displayName(), verified.name(), emailName(verified.email()));
            user = userService.createSocialUser(displayName, verified.email());
        }
        socialIdentityRepository.save(new SocialIdentity(user, request.provider(), verified.subject()));
        return user;
    }

    private String firstNonBlank(String... candidates) {
        for (String candidate : candidates) {
            if (candidate != null && !candidate.isBlank()) {
                return candidate.trim();
            }
        }
        return "Usuário";
    }

    private String emailName(String email) {
        return email.substring(0, email.indexOf('@'));
    }
}
