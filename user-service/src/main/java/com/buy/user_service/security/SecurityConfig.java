package com.buy.user_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration @EnableWebSecurity
public class SecurityConfig {
	private final JwtAuthFilter jwtFilter;

	public SecurityConfig(JwtAuthFilter filter) {
        this.jwtFilter = filter;        
    }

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

	/**
	 * Gestion des autorisations d'accès à l'API via analyse des requêtes HTML
	 * API stateless, register et login publics, tout le reste authentifié par JWT
	 * @param http {HttpSecurity} élément SpringSecurity lié à la requête
	 * @return {FilterChain} une série d'actions de vérification à appliquer
	 * @throws Exception 
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	    http
    	    .csrf(csrf -> csrf.disable())
			.formLogin(formLogin -> formLogin.disable())
			.httpBasic(httpBasic -> httpBasic.disable())
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
        	.authorizeHttpRequests(authorize -> authorize
				.requestMatchers(HttpMethod.POST, "/auth/register").permitAll()
				.requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
				.requestMatchers(HttpMethod.GET, "/users/public").permitAll()
				.requestMatchers(HttpMethod.GET, "/users/*/avatar").permitAll()
				.requestMatchers(HttpMethod.POST, "/users/me/avatar").hasRole("SELLER")
				.requestMatchers(HttpMethod.DELETE, "/users/me/avatar").hasRole("SELLER")
            	.anyRequest().authenticated()
				
				
        	)
			.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    	return http.build();
	}



    
}
