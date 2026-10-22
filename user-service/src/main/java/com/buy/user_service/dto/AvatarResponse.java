package com.buy.user_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AvatarResponse( 
    @NotBlank String extension,
    @NotNull byte[] rawData
) {} 