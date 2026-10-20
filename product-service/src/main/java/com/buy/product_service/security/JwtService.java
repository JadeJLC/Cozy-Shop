package com.buy.product_service.security;

import java.util.Optional;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;




@Component 
public class JwtService {
    @Value("${jwt.secret}")
    private String secretKey;
    @Value("${jwt.expiration-minutes}")
    private long expiration;

    private  SecretKey key;

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    @PostConstruct
    public void init() {
        if (secretKey.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET doit faire au moins 32 octets");
        }
        this.key =  Keys.hmacShaKeyFor(this.secretKey.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Vérifie la validité du token 
     * @param token Le token récupéré
     * @return UserClaims ou Optional vide
     */
    public Optional<UserClaims> parseToken(String token) {
        try {
        Jws<Claims> claimsJws = Jwts.parser()
            .verifyWith(key) 
            .build()
            .parseSignedClaims(token); 

        Claims claims = claimsJws.getPayload();

        if (claims.getSubject() == null || claims.get("role", String.class) == null) {
            log.debug("Token invalide : un des champs d'authentification manque" );
            return Optional.empty();
        }

        return Optional.of(new UserClaims(claims.getSubject(), claims.get("role", String.class)));
    } catch (JwtException | IllegalArgumentException e) {
        log.debug("Token invalide : {}", e.getMessage());
        return Optional.empty();
    }  
    }
}
