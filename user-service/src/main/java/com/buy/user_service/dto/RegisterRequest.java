package com.buy.user_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.buy.user_service.model.*;;;

public record RegisterRequest(
    @NotBlank(message = "Le nom est obligatoire") @Size(min = 3, max = 25, message = "Le nom doit faire entre 3 et 25 caractères") String name,
    @NotBlank(message = "L'email est obligatoire") @Email(message = "Veuillez entrer un email valide") String email,
    @NotBlank(message= "Merci de choisir un mot de passe") @Size(min = 8, max = 50, message = "Le mot de passe doit faire entre 8 et 50 caractères") String password,
    @NotNull Role role
) {}
