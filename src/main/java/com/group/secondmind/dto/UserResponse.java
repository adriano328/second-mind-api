package com.group.secondmind.dto;

import com.group.secondmind.model.AppUser;

public record UserResponse(Long id, String name, String email, String initials) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getInitials());
    }
}
