package com.buy.user_service.dto;

import com.buy.user_service.model.*;

public record UserResponse(
    String id,
    String name,
    String email,
    Role role,
    String avatar
) {
    public static UserResponse from(User user) {
        return new UserResponse(
        user.getId(),
        user.getName(),
        user.getEmail(),
        user.getRole(),
        user.getAvatar()
    );

    }
}
