package com.buy.user_service.service;

import com.buy.user_service.dto.AvatarResponse;
import com.buy.user_service.dto.UpdateProfileRequest;
import com.buy.user_service.exception.AvatarNotFoundException;
import com.buy.user_service.exception.EmailAlreadyUsedException;
import com.buy.user_service.exception.UserNotFoundException;
import com.buy.user_service.model.Role;
import com.buy.user_service.model.User;
import com.buy.user_service.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Complete UserServiceTest avec les cas limites non couverts
 * (utilisateur introuvable, avatar absent, DuplicateKeyException a la mise a jour, limite de 50 ids...).
 */
@ExtendWith(MockitoExtension.class)
public class UserServiceEdgeCasesTest {

    private static final String VALID_ID = "jesuisliddejean";
    private static final String INVALID_ID = "jesuisinvalide";

    @Mock
    private UserRepository userRepository;

    @Mock
    private AvatarService avatarService;

    @Mock
    private UserEventPublisher userEventPublisher;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("Recuperation d'avatar png - extension conservee")
    void getAvatarPngTest() {
        User user = new User();
        user.setId(VALID_ID);
        user.setAvatar("photo.png");
        byte[] bytes = new byte[]{4, 5};

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(user));
        Mockito.when(avatarService.loadAvatar("photo.png")).thenReturn(bytes);

        AvatarResponse response = userService.getAvatar(VALID_ID);

        Assertions.assertEquals("png", response.extension());
        Assertions.assertArrayEquals(bytes, response.rawData());
    }

    @Test
    @DisplayName("Recuperation d'avatar d'un user sans avatar - propage AvatarNotFoundException")
    void getAvatarWithoutAvatarTest() {
        User user = new User();
        user.setId(VALID_ID);
        user.setAvatar(null);

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(user));
        Mockito.when(avatarService.loadAvatar(null)).thenThrow(new AvatarNotFoundException());

        Assertions.assertThrows(AvatarNotFoundException.class, () -> userService.getAvatar(VALID_ID));
    }

    @Test
    @DisplayName("Recuperation d'avatar d'un user inexistant - leve UserNotFoundException")
    void getAvatarUserNotFoundTest() {
        Mockito.when(userRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> userService.getAvatar(INVALID_ID));
        Mockito.verifyNoInteractions(avatarService);
    }

    @Test
    @DisplayName("Mise a jour d'avatar d'un user inexistant - leve UserNotFoundException")
    void updateAvatarUserNotFoundTest() {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        Mockito.when(userRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> userService.updateAvatar(INVALID_ID, file));
        Mockito.verifyNoInteractions(avatarService);
    }

    @Test
    @DisplayName("Suppression d'avatar d'un user inexistant - leve UserNotFoundException")
    void removeAvatarUserNotFoundTest() {
        Mockito.when(userRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> userService.removeAvatar(INVALID_ID));
        Mockito.verifyNoInteractions(avatarService);
    }

    @Test
    @DisplayName("Suppression d'un user inexistant - leve UserNotFoundException sans rien publier")
    void deleteUserNotFoundTest() {
        Mockito.when(userRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> userService.deleteUser(INVALID_ID));

        Mockito.verify(userRepository, Mockito.never()).delete(Mockito.any());
        Mockito.verifyNoInteractions(userEventPublisher);
        Mockito.verifyNoInteractions(avatarService);
    }

    @Test
    @DisplayName("Mise a jour du profil d'un user inexistant - leve UserNotFoundException")
    void updateProfileUserNotFoundTest() {
        UpdateProfileRequest request = new UpdateProfileRequest("Jean", "jean@example.com");
        Mockito.when(userRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> userService.updateProfile(INVALID_ID, request));
        Mockito.verify(userRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Mise a jour du profil - DuplicateKeyException convertie en EmailAlreadyUsedException")
    void updateProfileDuplicateKeyTest() {
        User existing = new User();
        existing.setId(VALID_ID);
        existing.setEmail("ancien@example.com");
        existing.setRole(Role.CLIENT);

        UpdateProfileRequest request = new UpdateProfileRequest("Jean", "nouveau@example.com");

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(existing));
        Mockito.when(userRepository.existsByEmail("nouveau@example.com")).thenReturn(false);
        Mockito.when(userRepository.save(existing)).thenThrow(new DuplicateKeyException("Duplicate email"));

        Assertions.assertThrows(EmailAlreadyUsedException.class, () -> userService.updateProfile(VALID_ID, request));
    }

    @Test
    @DisplayName("Recherche de vendeurs avec exactement 50 ids - accepte")
    void findAllSellersExactly50IdsTest() {
        List<String> ids = IntStream.range(0, 50).mapToObj(i -> "id-" + i).toList();
        Mockito.when(userRepository.findAllById(ids)).thenReturn(Collections.emptyList());

        Assertions.assertTrue(userService.findAllSellers(ids).isEmpty());
        Mockito.verify(userRepository).findAllById(ids);
    }
}
