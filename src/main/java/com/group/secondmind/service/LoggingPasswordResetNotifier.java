package com.group.secondmind.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingPasswordResetNotifier implements PasswordResetNotifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingPasswordResetNotifier.class);

    @Override
    public void sendResetLink(String email, String rawToken) {
        LOGGER.debug("Password reset solicitado para {}. Token de desenvolvimento: {}", email, rawToken);
    }
}
