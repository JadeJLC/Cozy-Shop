package com.buy.user_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.buy.user_service.dto.UpdateProfileRequest;
import com.buy.user_service.dto.UserResponse;
import com.buy.user_service.service.UserService;

import jakarta.validation.Valid;

@RestController @RequestMapping ("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserResponse getUser(Authentication authentication) {
        return  userService.getById(authentication.getName());
    }

    @DeleteMapping("/me") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(Authentication authentication) {
        userService.deleteUser(authentication.getName());
    }

    @PutMapping("/me")  
    public UserResponse updateUser(Authentication authentication, @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(authentication.getName(), request);
    }

}
