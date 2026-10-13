package com.buy.user_service.security;
import java.util.Calendar;
import java.util.Date;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.management.RuntimeErrorException;

import org.springframework.stereotype.Component;

import com.buy.user_service.model.User;

import org.springframework.beans.factory.annotation.Value;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;




@Component 
public class JwtService {
    @Value("${JWT_SECRET}")
    private String secretKey;
    @Value("${jJWT_EXPIRATION_MINUTES}")
    private String expiration;

    @PostConstruct
    public SecretKey generateKey(String secretKey) {
        if (secretKey.length() < 32) {
            throw new RuntimeErrorException(null);
        }
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

     /**
     * Création d'un token d'identification pour l'utilisateur connecté
     * Récupère la date actuelle et la date d'expiration + le nom, le rôle et l'email de l'utilisateur
     * Encode le tout avec la clé secrète de l'API
     * @param user {User}
     * @return le token sous forme de String complète
     */
    public String generateToken(User user) {
        Date now = new Date();
        Date expiDate = addHoursToJavaUtilDate(now, 1);
        

        return Jwts.builder()
        .subject(user.getEmail())
        .issuedAt(now)
        .expiration(expiDate)
        .claim("role", user.getRole())
        .signWith(generateKey(secretKey))
        .compact();
    }

    // Fonction d'assistance pour generateToken pour calculer l'expiration du token
    private Date addHoursToJavaUtilDate(Date date, int hours) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, hours);
        return calendar.getTime();
    }

    /**
     * Fonction d'assistance de extractTokenData servant à vérifier la validité du token :
     * Clé de sécurité et date d'expiration
     * @param compact le token complet à vérifier
     * @return UserClaims ou null selon la validité du token
     */
    private Claims isTokenValid(CharSequence compact) {
        try {
        Jws<Claims> claimsJws = Jwts.parser()
            .verifyWith(generateKey(secretKey)) 
            .build()
            .parseSignedClaims(compact); 

        Claims claims = claimsJws.getPayload();
        return claims;

    } catch (JwtException | IllegalArgumentException e) {
        System.out.println("Token validation failed: " + e.getMessage());
        return null;
    }
    }

    // parseToken
    
}
