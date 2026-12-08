package com.buy.user_service.service;

import com.buy.user_service.dto.AvatarResponse;
import com.buy.user_service.dto.LoginRequest;
import com.buy.user_service.dto.PublicUserResponse;
import com.buy.user_service.dto.RegisterRequest;
import com.buy.user_service.dto.UpdateProfileRequest;
import com.buy.user_service.dto.UserResponse;
import com.buy.user_service.exception.EmailAlreadyUsedException;
import com.buy.user_service.exception.InvalidCredentialsException;
import com.buy.user_service.exception.InvalidRequestException;
import com.buy.user_service.exception.UserNotFoundException;
import com.buy.user_service.model.Role;
import com.buy.user_service.model.User;
import com.buy.user_service.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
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

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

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

    // --- FindUserById (existence / recherche via findById) ---

    @Test
    @DisplayName("FindUserById sur un user existant - Service")
    void findUserByIdExistingTest() {
        User user = new User();
        user.setId(VALID_ID);
        user.setName("Jean");
        user.setEmail("jean@example.com");
        user.setRole(Role.CLIENT);
        user.setAvatar("avatar.png");

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(user));

        UserResponse result = userService.getById(VALID_ID);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(VALID_ID, result.id());
        Mockito.verify(userRepository).findById(VALID_ID);
    }

    @Test
    @DisplayName("FindUserById sur un user inexistant - leve UserNotFoundException")
    void findUserByIdNotFoundTest() {
        Mockito.when(userRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        UserNotFoundException exception = Assertions.assertThrows(
                UserNotFoundException.class,
                () -> userService.getById(INVALID_ID)
        );

        Assertions.assertNotNull(exception);
        Mockito.verify(userRepository).findById(INVALID_ID);
        Mockito.verifyNoMoreInteractions(userRepository);
    }

    // --- GetUserById (recuperation complete du UserResponse) ---

    @Test
    @DisplayName("GetUserById d'un user existant - Service")
    void getUserByIdValidTest() {
        User userExpected = new User();
        userExpected.setId(VALID_ID);
        userExpected.setName("Claire");
        userExpected.setEmail("claire@example.com");
        userExpected.setRole(Role.SELLER);
        userExpected.setAvatar("claire.jpg");

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(userExpected));

        UserResponse userObtained = userService.getById(VALID_ID);

        Assertions.assertNotNull(userObtained);
        Assertions.assertEquals(userExpected.getId(), userObtained.id());
        Assertions.assertEquals(userExpected.getName(), userObtained.name());
        Assertions.assertEquals(userExpected.getEmail(), userObtained.email());
        Assertions.assertEquals(userExpected.getRole(), userObtained.role());
        Assertions.assertEquals(userExpected.getAvatar(), userObtained.avatar());
        Mockito.verify(userRepository).findById(VALID_ID);
    }

    @Test
    @DisplayName("GetUserById d'un user inexistant - Service")
    void getUserByIdInvalidTest() {
        Mockito.when(userRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> userService.getById(INVALID_ID));
        Mockito.verify(userRepository).findById(INVALID_ID);
        Mockito.verifyNoMoreInteractions(userRepository);
    }

    // --- registerUser ---

    @Test
    @DisplayName("Enregistrement d'un user valide - normalise l'email et encode le mot de passe")
    void registerValidUserTest() {
        RegisterRequest request = new RegisterRequest(
                "Jean Dupont",
                "  Jean.Dupont@Example.COM  ",
                "Secret123!",
                Role.CLIENT
        );

        Mockito.when(userRepository.existsByEmail("jean.dupont@example.com")).thenReturn(false);
        Mockito.when(passwordEncoder.encode("Secret123!")).thenReturn("hashed-secret");

        User savedUser = new User();
        savedUser.setId(VALID_ID);
        savedUser.setName("Jean Dupont");
        savedUser.setEmail("jean.dupont@example.com");
        savedUser.setPassword("hashed-secret");
        savedUser.setRole(Role.CLIENT);

        Mockito.when(userRepository.save(Mockito.any(User.class))).thenAnswer(invocation -> {
            User arg = invocation.getArgument(0);
            Assertions.assertEquals("jean.dupont@example.com", arg.getEmail());
            Assertions.assertEquals("hashed-secret", arg.getPassword());
            Assertions.assertEquals("Jean Dupont", arg.getName());
            Assertions.assertEquals(Role.CLIENT, arg.getRole());
            return savedUser;
        });

        UserResponse response = userService.registerUser(request);

        Assertions.assertEquals(VALID_ID, response.id());
        Assertions.assertEquals("jean.dupont@example.com", response.email());
        Assertions.assertEquals("Jean Dupont", response.name());
        Assertions.assertEquals(Role.CLIENT, response.role());
        Mockito.verify(userRepository).existsByEmail("jean.dupont@example.com");
        Mockito.verify(passwordEncoder).encode("Secret123!");
        Mockito.verify(userRepository).save(Mockito.any(User.class));
    }

    @Test
    @DisplayName("Enregistrement d'un user avec email deja utilise - leve EmailAlreadyUsedException")
    void registerInvalidUserWhenEmailAlreadyExistsTest() {
        RegisterRequest request = new RegisterRequest(
                "Jean",
                "Jean@Example.com",
                "Secret123!",
                Role.CLIENT
        );

        Mockito.when(userRepository.existsByEmail("jean@example.com")).thenReturn(true);

        Assertions.assertThrows(EmailAlreadyUsedException.class, () -> userService.registerUser(request));

        Mockito.verify(userRepository).existsByEmail("jean@example.com");
        Mockito.verify(userRepository, Mockito.never()).save(Mockito.any());
        Mockito.verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("Enregistrement d'un user - DuplicateKeyException convertie en EmailAlreadyUsedException")
    void registerUserWhenDuplicateKeyExceptionTest() {
        RegisterRequest request = new RegisterRequest(
                "Jean",
                "jean@example.com",
                "Secret123!",
                Role.CLIENT
        );

        Mockito.when(userRepository.existsByEmail("jean@example.com")).thenReturn(false);
        Mockito.when(passwordEncoder.encode("Secret123!")).thenReturn("hashed");
        Mockito.when(userRepository.save(Mockito.any(User.class)))
                .thenThrow(new DuplicateKeyException("Duplicate email"));

        Assertions.assertThrows(EmailAlreadyUsedException.class, () -> userService.registerUser(request));
    }

    // --- authenticateUser ---

    @Test
    @DisplayName("Authentification d'un user valide - Service")
    void authentificationValidTest() {
        LoginRequest request = new LoginRequest("  JEAN@EXAMPLE.COM ", "Secret123!");

        User user = new User();
        user.setId(VALID_ID);
        user.setEmail("jean@example.com");
        user.setPassword("hashed-secret");

        Mockito.when(userRepository.findByEmail("jean@example.com")).thenReturn(Optional.of(user));
        Mockito.when(passwordEncoder.matches("Secret123!", "hashed-secret")).thenReturn(true);

        User authenticated = userService.authenticateUser(request);

        Assertions.assertSame(user, authenticated);
        Mockito.verify(userRepository).findByEmail("jean@example.com");
        Mockito.verify(passwordEncoder).matches("Secret123!", "hashed-secret");
    }

    @Test
    @DisplayName("Authentification d'un user inexistant - leve InvalidCredentialsException")
    void authentificationUserNotFoundTest() {
        LoginRequest request = new LoginRequest("inconnu@example.com", "Secret123!");
        Mockito.when(userRepository.findByEmail("inconnu@example.com")).thenReturn(Optional.empty());

        Assertions.assertThrows(InvalidCredentialsException.class, () -> userService.authenticateUser(request));

        Mockito.verify(passwordEncoder, Mockito.never()).matches(Mockito.any(), Mockito.any());
    }

    @Test
    @DisplayName("Authentification d'un user avec mauvais mot de passe - leve InvalidCredentialsException")
    void authentificationInvalidPasswordTest() {
        LoginRequest request = new LoginRequest("jean@example.com", "MauvaisMdp");

        User user = new User();
        user.setEmail("jean@example.com");
        user.setPassword("hashed-secret");

        Mockito.when(userRepository.findByEmail("jean@example.com")).thenReturn(Optional.of(user));
        Mockito.when(passwordEncoder.matches("MauvaisMdp", "hashed-secret")).thenReturn(false);

        Assertions.assertThrows(InvalidCredentialsException.class, () -> userService.authenticateUser(request));
    }

    // --- updateProfile ---

    @Test
    @DisplayName("Mise a jour du profil valide avec nouvel email disponible")
    void updateProfileValidTest() {
        User existing = new User();
        existing.setId(VALID_ID);
        existing.setName("Ancien Nom");
        existing.setEmail("ancien@example.com");
        existing.setRole(Role.CLIENT);

        UpdateProfileRequest request = new UpdateProfileRequest("Nouveau Nom", "  NOUVEAU@example.com ");

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(existing));
        Mockito.when(userRepository.existsByEmail("nouveau@example.com")).thenReturn(false);
        Mockito.when(userRepository.save(existing)).thenReturn(existing);

        UserResponse response = userService.updateProfile(VALID_ID, request);

        Assertions.assertEquals("Nouveau Nom", response.name());
        Assertions.assertEquals("nouveau@example.com", response.email());
        Mockito.verify(userRepository).save(existing);
    }

    @Test
    @DisplayName("Mise a jour du profil - garde le meme email sans verifier l'unicite")
    void updateProfileSameEmailTest() {
        User existing = new User();
        existing.setId(VALID_ID);
        existing.setName("Ancien Nom");
        existing.setEmail("jean@example.com");

        UpdateProfileRequest request = new UpdateProfileRequest("Nouveau Nom", "JEAN@example.com");

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(existing));
        Mockito.when(userRepository.save(existing)).thenReturn(existing);

        UserResponse response = userService.updateProfile(VALID_ID, request);

        Assertions.assertEquals("Nouveau Nom", response.name());
        Assertions.assertEquals("jean@example.com", response.email());
        Mockito.verify(userRepository, Mockito.never()).existsByEmail(Mockito.any());
    }

    @Test
    @DisplayName("Mise a jour du profil - email deja utilise leve EmailAlreadyUsedException")
    void updateProfileEmailAlreadyUsedTest() {
        User existing = new User();
        existing.setId(VALID_ID);
        existing.setEmail("jean@example.com");

        UpdateProfileRequest request = new UpdateProfileRequest("Jean", "pris@example.com");

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(existing));
        Mockito.when(userRepository.existsByEmail("pris@example.com")).thenReturn(true);

        Assertions.assertThrows(EmailAlreadyUsedException.class, () -> userService.updateProfile(VALID_ID, request));
        Mockito.verify(userRepository, Mockito.never()).save(Mockito.any());
    }

    // --- deleteUser ---

    @Test
    @DisplayName("Suppression d'un user existant - supprime en base, publie l'evenement et supprime l'avatar")
    void deleteUserValidTest() {
        User user = new User();
        user.setId(VALID_ID);
        user.setAvatar("avatar.png");

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(user));

        userService.deleteUser(VALID_ID);

        InOrder inOrder = Mockito.inOrder(userRepository, userEventPublisher, avatarService);
        inOrder.verify(userRepository).delete(user);
        inOrder.verify(userEventPublisher).publishUserDeleted(VALID_ID);
        inOrder.verify(avatarService).deleteAvatar("avatar.png");
    }

    // --- getAvatar / updateAvatar / removeAvatar ---

    @Test
    @DisplayName("Recuperation d'avatar - normalise l'extension jpg en jpeg")
    void getAvatarJpgNormalizedToJpegTest() {
        User user = new User();
        user.setId(VALID_ID);
        user.setAvatar("photo.JPG");

        byte[] bytes = new byte[]{1, 2, 3};
        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(user));
        Mockito.when(avatarService.loadAvatar("photo.JPG")).thenReturn(bytes);

        AvatarResponse response = userService.getAvatar(VALID_ID);

        Assertions.assertEquals("jpeg", response.extension());
        Assertions.assertArrayEquals(bytes, response.rawData());
    }

    @Test
    @DisplayName("Mise a jour d'avatar valide - sauvegarde, met a jour l'utilisateur et supprime l'ancien avatar")
    void updateAvatarValidTest() {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        User user = new User();
        user.setId(VALID_ID);
        user.setAvatar("old.png");

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(user));
        Mockito.when(avatarService.saveUploadedFile(file)).thenReturn("new.png");
        Mockito.when(userRepository.save(user)).thenReturn(user);

        UserResponse response = userService.updateAvatar(VALID_ID, file);

        Assertions.assertEquals("new.png", response.avatar());
        Mockito.verify(avatarService).deleteAvatar("old.png");
        Mockito.verify(avatarService, Mockito.never()).deleteAvatar("new.png");
    }

    @Test
    @DisplayName("Mise a jour d'avatar - si save echoue, supprime le nouveau fichier et propage l'erreur")
    void updateAvatarSaveFailsRollsBackNewFileTest() {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        User user = new User();
        user.setId(VALID_ID);
        user.setAvatar("old.png");

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(user));
        Mockito.when(avatarService.saveUploadedFile(file)).thenReturn("new.png");
        Mockito.when(userRepository.save(user)).thenThrow(new RuntimeException("DB error"));

        Assertions.assertThrows(RuntimeException.class, () -> userService.updateAvatar(VALID_ID, file));

        Mockito.verify(avatarService).deleteAvatar("new.png");
        Mockito.verify(avatarService, Mockito.never()).deleteAvatar("old.png");
    }

    @Test
    @DisplayName("Suppression d'avatar existant - met avatar a null, sauvegarde et supprime le fichier")
    void removeAvatarWhenPresentTest() {
        User user = new User();
        user.setId(VALID_ID);
        user.setAvatar("avatar.png");

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(user));
        Mockito.when(userRepository.save(user)).thenReturn(user);

        userService.removeAvatar(VALID_ID);

        Assertions.assertNull(user.getAvatar());
        Mockito.verify(userRepository).save(user);
        Mockito.verify(avatarService).deleteAvatar("avatar.png");
    }

    @Test
    @DisplayName("Suppression d'avatar inexistant - ne fait rien")
    void removeAvatarWhenNullTest() {
        User user = new User();
        user.setId(VALID_ID);
        user.setAvatar(null);

        Mockito.when(userRepository.findById(VALID_ID)).thenReturn(Optional.of(user));

        userService.removeAvatar(VALID_ID);

        Mockito.verify(userRepository, Mockito.never()).save(Mockito.any());
        Mockito.verifyNoInteractions(avatarService);
    }

    // --- findAllSellers ---

    @Test
    @DisplayName("Recherche de vendeurs avec liste valide")
    void findAllSellersValidTest() {
        List<String> ids = List.of("id1", "id2");

        User seller1 = new User();
        seller1.setId("id1");
        seller1.setName("Vendeur 1");
        seller1.setAvatar("v1.png");
        seller1.setRole(Role.SELLER);

        User seller2 = new User();
        seller2.setId("id2");
        seller2.setName("Vendeur 2");
        seller2.setAvatar("v2.png");
        seller2.setRole(Role.SELLER);

        Mockito.when(userRepository.findAllById(ids)).thenReturn(List.of(seller1, seller2));

        List<PublicUserResponse> result = userService.findAllSellers(ids);

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("id1", result.get(0).id());
        Assertions.assertEquals("Vendeur 1", result.get(0).name());
        Assertions.assertEquals("v1.png", result.get(0).avatar());
        Assertions.assertEquals(Role.SELLER, result.get(0).role());
    }

    @Test
    @DisplayName("Recherche de vendeurs avec liste vide - leve InvalidRequestException")
    void findAllSellersEmptyListTest() {
        Assertions.assertThrows(InvalidRequestException.class, () -> userService.findAllSellers(Collections.emptyList()));
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("Recherche de vendeurs avec plus de 50 ids - leve InvalidRequestException")
    void findAllSellersMoreThan50IdsTest() {
        List<String> tooManyIds = IntStream.range(0, 51)
                .mapToObj(i -> "id-" + i)
                .toList();

        Assertions.assertThrows(InvalidRequestException.class, () -> userService.findAllSellers(tooManyIds));
        Mockito.verifyNoInteractions(userRepository);
    }
}