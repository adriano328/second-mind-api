package com.group.secondmind.service;

import com.group.secondmind.model.AppUser;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserService userService;

    public CurrentUserService(UserService userService) {
        this.userService = userService;
    }

    public AppUser require(Authentication authentication) {
        return userService.requireByEmail(authentication.getName());
    }
}
