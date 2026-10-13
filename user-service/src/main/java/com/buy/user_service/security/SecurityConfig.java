package com.buy.user_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration @EnableWebSecurity
public class SecurityConfig {

    /**
	 * Gestion des mots de passe via PasswordEncoder, fourni par SpringBoot
	 * Encode les mots de passe selon la méthode moderne la plus sécurisée, sans casser les précédents mots de passe
	 */
    @Bean
    public PasswordEncoder createPasswordEncoder() {
		PasswordEncoder passwordEncoder =
		PasswordEncoderFactories.createDelegatingPasswordEncoder();
		return passwordEncoder;
	}
    
}
