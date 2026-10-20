package com.buy.product_service.security;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component 
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    public JwtAuthFilter(JwtService service) {
        this.jwtService = service;        
    }
  
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) 
    throws ServletException, IOException {
        // Récupération du token
        String extractedHeader = request.getHeader("Authorization");
        if (extractedHeader != null && extractedHeader.startsWith("Bearer ")) {
            extractedHeader = extractedHeader.substring(7);
            Optional<UserClaims> userClaimsOpt = jwtService.parseToken(extractedHeader);  

            userClaimsOpt.ifPresent(claims -> {
                // Génère des informations de role pour SpringSecurity, qui demande un type spécifique
                List<SimpleGrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + claims.role())
                );
    
                 // Envoie l'id et le rôle à SpringSecurity
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    claims.id(), 
                    null, 
                    authorities
                );
    
                // Fabrique le token
                SecurityContextHolder.getContext().setAuthentication(authToken);
            });
        }
        
        // Une fois le filtre fini, on passe aux étapes de vérification suivantes
        filterChain.doFilter(request, response); 
    }    
}