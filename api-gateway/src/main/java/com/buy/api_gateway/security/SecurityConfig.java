package com.buy.api_gateway.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration @EnableWebSecurity @EnableMethodSecurity
public class SecurityConfig {
	private final JwtAuthFilter jwtFilter;

	public SecurityConfig(JwtAuthFilter filter) {
        this.jwtFilter = filter;        
    }

	@Bean
	public CorsConfigurationSource createCorsConfig() {
		CorsConfiguration corsData = new CorsConfiguration();

		corsData.setAllowedOriginPatterns(List.of("http://localhost:4200"));
		corsData.setAllowedHeaders(List.of("*"));
		corsData.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));

		UrlBasedCorsConfigurationSource urlCors = new UrlBasedCorsConfigurationSource();
		urlCors.registerCorsConfiguration("/**", corsData);

		return urlCors;
	}

	/**
	 * Gestion des autorisations d'accès à l'API via analyse des requêtes HTML
	 * API stateless, accès aux produits public, tout le reste authentifié par JWT
	 * @param http {HttpSecurity} élément SpringSecurity lié à la requête
	 * @return {FilterChain} une série d'actions de vérification à appliquer
	 * @throws Exception 
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	    http
    	    .csrf(csrf -> csrf.disable())
			.cors(cors -> cors.configurationSource(createCorsConfig()))
			.formLogin(formLogin -> formLogin.disable())
			.httpBasic(httpBasic -> httpBasic.disable())
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
        	.authorizeHttpRequests(authorize -> authorize
				.requestMatchers(HttpMethod.GET, "/products").permitAll()
				.requestMatchers(HttpMethod.GET, "/products/*").permitAll()
				.requestMatchers(HttpMethod.POST, "/auth/register").permitAll()
				.requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
				.requestMatchers(HttpMethod.GET, "/users/public").permitAll()
				.requestMatchers(HttpMethod.GET, "/users/*/avatar").permitAll()
				.requestMatchers(HttpMethod.GET, "/media/product/*").permitAll()
				.requestMatchers(HttpMethod.GET, "/media/*/file").permitAll()
            	.anyRequest().authenticated()
				
				
        	)
			.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    	return http.build();
	}



    
}
