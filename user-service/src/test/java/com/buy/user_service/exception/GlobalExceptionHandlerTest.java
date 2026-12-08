package com.buy.user_service.exception;

import com.buy.user_service.dto.ErrorResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.List;

public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        ReflectionTestUtils.setField(handler, "maxSize", DataSize.ofMegabytes(10));
    }

    @Test
    @DisplayName("EmailAlreadyUsedException - 409")
    void emailAlreadyUsedTest() {
        ResponseEntity<ErrorResponse> response = handler.handleEmailAlreadyUsed(new EmailAlreadyUsedException());

        Assertions.assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        Assertions.assertEquals(409, response.getBody().status());
    }

    @Test
    @DisplayName("InvalidCredentialsException - 401")
    void invalidCredentialsTest() {
        ResponseEntity<ErrorResponse> response = handler.handleInvalidCredentials(new InvalidCredentialsException());

        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        Assertions.assertEquals(401, response.getBody().status());
    }

    @Test
    @DisplayName("UserNotFoundException et AvatarNotFoundException - 404")
    void notFoundTest() {
        Assertions.assertEquals(HttpStatus.NOT_FOUND, handler.handleUserNotFound(new UserNotFoundException()).getStatusCode());
        Assertions.assertEquals(HttpStatus.NOT_FOUND, handler.handleAvatarNotFound(new AvatarNotFoundException()).getStatusCode());
    }

    @Test
    @DisplayName("InvalidFileException et InvalidRequestException - 400 avec le message de l'exception")
    void badRequestTest() {
        ResponseEntity<ErrorResponse> file = handler.handleInvalidFile(new InvalidFileException("fichier KO"));
        ResponseEntity<ErrorResponse> request = handler.handleInvalidRequest(new InvalidRequestException("requete KO"));

        Assertions.assertEquals(HttpStatus.BAD_REQUEST, file.getStatusCode());
        Assertions.assertEquals("fichier KO", file.getBody().message());
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, request.getStatusCode());
        Assertions.assertEquals("requete KO", request.getBody().message());
    }

    @Test
    @DisplayName("MethodArgumentNotValidException - 400 avec le detail des champs")
    void methodArgumentNotValidTest() {
        MethodArgumentNotValidException exception = Mockito.mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = Mockito.mock(BindingResult.class);
        Mockito.when(exception.getBindingResult()).thenReturn(bindingResult);
        Mockito.when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("registerRequest", "email", "Veuillez entrer un email valide")));

        ResponseEntity<ErrorResponse> response = handler.handleMethodArgumentNotValid(exception);

        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Assertions.assertEquals("Données invalides", response.getBody().message());
        Assertions.assertEquals("Veuillez entrer un email valide", response.getBody().errors().get("email"));
    }

    @Test
    @DisplayName("MaxUploadSizeExceededException - 413 avec la taille maximale")
    void maxUploadSizeTest() {
        ResponseEntity<ErrorResponse> response = handler.handleMaxUploadSizeExceeded(new MaxUploadSizeExceededException(10));

        Assertions.assertEquals(HttpStatus.CONTENT_TOO_LARGE, response.getStatusCode());
        Assertions.assertTrue(response.getBody().message().contains("10Mo"));
    }

    @Test
    @DisplayName("Exception inattendue - 500 sans fuite du message interne")
    void unexpectedExceptionTest() {
        ResponseEntity<ErrorResponse> response = handler.handleExceptions(new RuntimeException("secret interne"));

        Assertions.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Assertions.assertFalse(response.getBody().message().contains("secret interne"));
    }
}
