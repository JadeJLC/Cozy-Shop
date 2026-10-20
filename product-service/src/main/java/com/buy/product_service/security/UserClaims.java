package com.buy.product_service.security;

import java.util.Objects;


/**
 * UserClaims contient les données d'autorisation d'accès de l'utilisateur, récupérées dans le token
 * Constructeur personnalisé pour éviter les données nulles
 * @param id {String} 
 * @param role {String} SELLER/CLIENT
 */
public record UserClaims(String id, String role) {
    public UserClaims {
        Objects.requireNonNull(id);
        Objects.requireNonNull(role);
    }
}