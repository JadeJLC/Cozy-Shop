package com.buy.media_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration @EnableWebSecurity @EnableMethodSecurity
public class SecurityConfig {
	private final JwtAuthFilter jwtFilter;

	public SecurityConfig(JwtAuthFilter filter) {
        this.jwtFilter = filter;        
    }

	/**
	 * Gestion des autorisations d'accès à l'API via analyse des requêtes HTML
	 * API stateless, accès aux médias public, tout le reste authentifié par JWT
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
				.requestMatchers(HttpMethod.GET, "/media/product/*").permitAll()
				.requestMatchers(HttpMethod.GET, "/media/*/file").permitAll()
            	.anyRequest().authenticated()
				
				
        	)
			.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    	return http.build();
	}



    
}
