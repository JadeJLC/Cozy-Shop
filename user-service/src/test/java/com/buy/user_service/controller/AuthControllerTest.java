package com.buy.user_service.controller;

import com.buy.user_service.dto.LoginRequest;
import com.buy.user_service.dto.LoginResponse;
import com.buy.user_service.dto.RegisterRequest;
import com.buy.user_service.dto.UserResponse;
import com.buy.user_service.exception.EmailAlreadyUsedException;
import com.buy.user_service.exception.InvalidCredentialsException;
import com.buy.user_service.model.Role;
import com.buy.user_service.model.User;
import com.buy.user_service.security.JwtService;
import com.buy.user_service.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    private static final String VALID_ID = "jesuisliddejean";

    @Mock
    private JwtService jwtService;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    @Test
    @DisplayName("register - Controller")
    void registerTest() {
        RegisterRequest request = new RegisterRequest("Jean", "jean@mail.com", "Secret123!", Role.CLIENT);
        UserResponse expected = new UserResponse(VALID_ID, "Jean", "jean@mail.com", Role.CLIENT, null);
        Mockito.when(userService.registerUser(request)).thenReturn(expected);

        UserResponse result = authController.register(request);

        Assertions.assertEquals(expected, result);
        Mockito.verify(userService).registerUser(request);
    }

    @Test
    @DisplayName("register avec email deja utilise - propage EmailAlreadyUsedException")
    void registerEmailAlreadyUsedTest() {
        RegisterRequest request = new RegisterRequest("Jean", "jean@mail.com", "Secret123!", Role.CLIENT);
        Mockito.when(userService.registerUser(request)).thenThrow(new EmailAlreadyUsedException());

        Assertions.assertThrows(EmailAlreadyUsedException.class, () -> authController.register(request));
    }

    @Test
    @DisplayName("login valide - renvoie le token genere")
    void loginValidTest() {
        LoginRequest request = new LoginRequest("jean@mail.com", "Secret123!");
        User user = new User();
        user.setId(VALID_ID);
        user.setRole(Role.CLIENT);

        Mockito.when(userService.authenticateUser(request)).thenReturn(user);
        Mockito.when(jwtService.generateToken(user)).thenReturn("token-jwt");

        LoginResponse result = authController.login(request);

        Assertions.assertEquals("token-jwt", result.token());
        Mockito.verify(userService).authenticateUser(request);
        Mockito.verify(jwtService).generateToken(user);
    }

    @Test
    @DisplayName("login invalide - propage InvalidCredentialsException et ne genere pas de token")
    void loginInvalidCredentialsTest() {
        LoginRequest request = new LoginRequest("jean@mail.com", "MauvaisMdp");
        Mockito.when(userService.authenticateUser(request)).thenThrow(new InvalidCredentialsException());

        Assertions.assertThrows(InvalidCredentialsException.class, () -> authController.login(request));
        Mockito.verifyNoInteractions(jwtService);
    }
}
