package com.group.secondmind.dto;

import com.group.secondmind.model.AuthProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SocialLoginRequest(
        @NotNull AuthProvider provider,
        @NotBlank String idToken,
        String displayName,
        boolean rememberMe
) {
}
