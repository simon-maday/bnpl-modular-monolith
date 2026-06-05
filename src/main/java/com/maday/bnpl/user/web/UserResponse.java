package com.maday.bnpl.user.web;

import com.maday.bnpl.user.domain.User;

public record UserResponse(
        Long id,
        String username,
        String name
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getName()
        );
    }
}