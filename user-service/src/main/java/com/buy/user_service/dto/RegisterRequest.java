package com.buy.user_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.buy.user_service.model.*;;;

public record RegisterRequest(
    @NotBlank @Size(min = 3) String name,
    @NotBlank @Email String email,
    @NotBlank @Size(min = 8, max = 72) String password,
    @NotNull Role role
) {}
