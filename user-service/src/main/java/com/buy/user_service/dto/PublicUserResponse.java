package com.buy.user_service.dto;

import com.buy.user_service.model.*;

public record PublicUserResponse(
    String id,
    String name,
    String avatar
) {
    public static PublicUserResponse from(User user) {
        return new PublicUserResponse(
        user.getId(),
        user.getName(),
        user.getAvatar()
    );

    }
}
