package com.group.secondmind.service;

public interface PasswordResetNotifier {
    void sendResetLink(String email, String rawToken);
}
