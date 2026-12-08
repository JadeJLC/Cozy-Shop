package com.buy.user_service.controller;

import com.buy.user_service.dto.AvatarResponse;
import com.buy.user_service.dto.PublicUserResponse;
import com.buy.user_service.dto.UpdateProfileRequest;
import com.buy.user_service.dto.UserResponse;
import com.buy.user_service.model.Role;
import com.buy.user_service.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    String VALID_ID = "jesuisliddeJean";

    @Mock
    private UserService userService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserController userController;

    @Test
    @DisplayName("getUser - Controller")
    void getUserTest() {

        Mockito.when(authentication.getName()).thenReturn(VALID_ID);

        UserResponse expected = new UserResponse(VALID_ID, "Jean", "jean@mail.com", Role.CLIENT, "photoJean");
        Mockito.when(userService.getById(VALID_ID)).thenReturn(expected);

        UserResponse result = userController.getUser(authentication);
        Assertions.assertEquals(expected, result);

        Mockito.verify(userService).getById(VALID_ID);
    }

    @Test
    @DisplayName("deleteUser - Controller")
    void deleteUserTest() {
        Mockito.when(authentication.getName()).thenReturn(VALID_ID);

        userController.deleteUser(authentication);

        Mockito.verify(userService).deleteUser(VALID_ID);
    }

    @Test
    @DisplayName("updateUser - Controller")
    void updateUserTest() {
        Mockito.when(authentication.getName()).thenReturn(VALID_ID);

        UpdateProfileRequest request = new UpdateProfileRequest("Jean", "jean@mail.com");
        UserResponse expected = new UserResponse(VALID_ID, "Jean", "jean@mail.com", Role.CLIENT, null);
        Mockito.when(userService.updateProfile(VALID_ID, request)).thenReturn(expected);

        UserResponse result = userController.updateUser(authentication, request);

        Assertions.assertEquals(expected, result);
        Mockito.verify(userService).updateProfile(VALID_ID, request);
    }

    @Test
    @DisplayName("getUserAvatar - renvoie les octets avec le bon content-type")
    void getUserAvatarTest() {
        byte[] bytes = new byte[]{1, 2, 3};
        Mockito.when(userService.getAvatar(VALID_ID)).thenReturn(new AvatarResponse("png", bytes));

        ResponseEntity<byte[]> result = userController.getUserAvatar(VALID_ID);

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertEquals(MediaType.IMAGE_PNG, result.getHeaders().getContentType());
        Assertions.assertArrayEquals(bytes, result.getBody());
    }

    @Test
    @DisplayName("getUserAvatar - extension jpeg")
    void getUserAvatarJpegTest() {
        Mockito.when(userService.getAvatar(VALID_ID)).thenReturn(new AvatarResponse("jpeg", new byte[]{9}));

        ResponseEntity<byte[]> result = userController.getUserAvatar(VALID_ID);

        Assertions.assertEquals(MediaType.IMAGE_JPEG, result.getHeaders().getContentType());
    }

    @Test
    @DisplayName("addAvatar - Controller")
    void addAvatarTest() {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        Mockito.when(authentication.getName()).thenReturn(VALID_ID);

        UserResponse expected = new UserResponse(VALID_ID, "Jean", "jean@mail.com", Role.SELLER, "new.png");
        Mockito.when(userService.updateAvatar(VALID_ID, file)).thenReturn(expected);

        UserResponse result = userController.addAvatar(authentication, file);

        Assertions.assertEquals(expected, result);
        Mockito.verify(userService).updateAvatar(VALID_ID, file);
    }

    @Test
    @DisplayName("removeAvatar - Controller")
    void removeAvatarTest() {
        Mockito.when(authentication.getName()).thenReturn(VALID_ID);

        userController.removeAvatar(authentication);

        Mockito.verify(userService).removeAvatar(VALID_ID);
    }

    @Test
    @DisplayName("getSellersById - Controller")
    void getSellersByIdTest() {
        List<String> ids = List.of("id1", "id2");
        List<PublicUserResponse> expected = List.of(
                new PublicUserResponse("id1", "Vendeur 1", "v1.png", Role.SELLER),
                new PublicUserResponse("id2", "Vendeur 2", null, Role.SELLER)
        );
        Mockito.when(userService.findAllSellers(ids)).thenReturn(expected);

        List<PublicUserResponse> result = userController.getSellersById(ids);

        Assertions.assertEquals(expected, result);
        Mockito.verify(userService).findAllSellers(ids);
    }
}
