package com.buy.user_service.security;

import java.util.Objects;


import jakarta.validation.constraints.NotBlank;

/**
 * UserClaims contient les données d'autorisation d'accès de l'utilisateur, récupérées dans le token
 * Constructeur personnalisé pour éviter les données nulles
 * @param email {String} 
 * @param role {String} admin/user
 */
public record UserClaims(@NotBlank String id, @NotBlank String role) {
    public UserClaims {
        Objects.requireNonNull(id);
        Objects.requireNonNull(role);
    }
}