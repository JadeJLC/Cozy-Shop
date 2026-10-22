package com.buy.user_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.buy.user_service.dto.LoginRequest;
import com.buy.user_service.dto.LoginResponse;
import com.buy.user_service.dto.RegisterRequest;
import com.buy.user_service.dto.UserResponse;
import com.buy.user_service.model.User;
import com.buy.user_service.security.JwtService;
import com.buy.user_service.service.UserService;

import jakarta.validation.Valid;

@RestController @RequestMapping("/auth")
public class AuthController {
    private final JwtService jwtService;
    private final UserService userService;

    public AuthController(JwtService jwtService, UserService userService) {
        this.jwtService = jwtService;        
        this.userService = userService;
    }

    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return userService.registerUser(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        User user = userService.authenticateUser(request);
        String token = jwtService.generateToken(user);

        return new LoginResponse(token);
    }
    
}
