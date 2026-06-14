package com.group.secondmind.controller;

import com.group.secondmind.dto.AuthResponse;
import com.group.secondmind.dto.ForgotPasswordRequest;
import com.group.secondmind.dto.LoginRequest;
import com.group.secondmind.dto.RefreshTokenRequest;
import com.group.secondmind.dto.RegistrationForm;
import com.group.secondmind.dto.ResetPasswordRequest;
import com.group.secondmind.dto.SocialLoginRequest;
import com.group.secondmind.dto.UserResponse;
import com.group.secondmind.service.AuthService;
import com.group.secondmind.service.CurrentUserService;
import com.group.secondmind.service.PasswordResetService;
import com.group.secondmind.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;
    private final PasswordResetService passwordResetService;
    private final CurrentUserService currentUserService;

    public AuthController(AuthService authService,
                          TokenService tokenService,
                          PasswordResetService passwordResetService,
                          CurrentUserService currentUserService) {
        this.authService = authService;
        this.tokenService = tokenService;
        this.passwordResetService = passwordResetService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegistrationForm form) {
        return authService.register(form);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/social")
    public AuthResponse social(@Valid @RequestBody SocialLoginRequest request) {
        return authService.socialLogin(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return tokenService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        tokenService.revoke(request.refreshToken());
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.request(request.email());
        return ResponseEntity.accepted().body(Map.of(
                "message", "Se o e-mail estiver cadastrado, as instruções serão enviadas."
        ));
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.reset(request.token(), request.newPassword());
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return UserResponse.from(currentUserService.require(authentication));
    }
}
