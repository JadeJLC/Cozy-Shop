package com.buy.user_service.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.buy.user_service.dto.*;
import com.buy.user_service.exception.EmailAlreadyUsedException;
import com.buy.user_service.exception.InvalidCredentialsException;
import com.buy.user_service.exception.InvalidRequestException;
import com.buy.user_service.exception.UserNotFoundException;
import com.buy.user_service.model.*;
import com.buy.user_service.repository.UserRepository;

import org.springframework.dao.DuplicateKeyException;

@Service 
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private  final AvatarService avatarService;
    private  final UserEventPublisher userEventPublisher;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AvatarService avatarService, UserEventPublisher userEventPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.avatarService = avatarService;
        this.userEventPublisher = userEventPublisher;
    }

    // #region ***** Helpers
    /**
     * Retire les majuscules et espaces éventuels de l'email pour la comparaison
     * @param email Email à vérifier
     * @return Email normalisé
     */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Vérifie si l'utilisateur existe à partir de son id ou envoie une erreur UserNotFound
     * @param id Utilisateur à rechercher
     * @return L'utilisateur s'il est retrouvé
     */
    private User findUserIfExists(String id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new UserNotFoundException();
        }

        return user.get();
    }

    // #endregion

    //#region ***** Gestion des utilisateurs
    /**
     * Enregistrement d'un nouvel utilisateur à partir d'une requête d'inscription
     * @param request RegisterRequest : email, mdp, nom, rôle
     * @return UserResponse renvoyé au client, affiché (donc sans mdp)
     */
    public UserResponse registerUser(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        String hashedPassword = passwordEncoder.encode(request.password());

        User user = new User();
            user.setName(request.name());
            user.setEmail(email);
            user.setPassword(hashedPassword);
            user.setRole(request.role());
            
        try {
            User saved = userRepository.save(user);       
            return UserResponse.from(saved);
        } catch (DuplicateKeyException e) {
            throw new EmailAlreadyUsedException();
        }
    }
    
    /**
     * Authentification d'un utilisateur à partir d'une requête de connexion
     * @param request LoginRequest : email, mdp
     * @return User pour la connexion
     */
    public User authenticateUser(LoginRequest request) {
        String email = normalizeEmail(request.email());
        Optional<User> user = userRepository.findByEmail(email);
        
        if (user.isEmpty() || !passwordEncoder.matches(request.password(), user.get().getPassword())) {
            throw new InvalidCredentialsException();
        } 
 
        return user.get();
    }

    /**
     * Récupère et renvoie les informations d'un utilisateur via son id
     * @param id id unique de l'utilisateur
     * @return UserResponse renvoyé au client, affiché
     */
    public UserResponse getById(String id) {
        User user = findUserIfExists(id);

        return UserResponse.from(user);
    }

    /**
     * Mise à jour du profil d'un utilisateur : nom et email uniquement
     * @param id Utilisateur à mettre à jour
     * @param request UpdateProfileRequest contenant les nouvelles informations
     * @return UserResponse envoyé au client et affiché
     */
    public UserResponse updateProfile(String id, UpdateProfileRequest request) {
        User user = findUserIfExists(id);
        String email = normalizeEmail(request.email());
        if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        user.setName(request.name());
        user.setEmail(email);

         try {
            User saved = userRepository.save(user);       
            return UserResponse.from(saved);
        } catch (DuplicateKeyException e) {
            throw new EmailAlreadyUsedException();
        }
    }

    /**
     * Suppression d'un utilisateur
     * @param id Utilisateur à supprimer
     */
    public void deleteUser(String id) {
        User user = findUserIfExists(id);
        String avatar = user.getAvatar();

        userRepository.delete(user);
        userEventPublisher.publishUserDeleted(id);
        avatarService.deleteAvatar(avatar);
    }

    //#endregion

    //#region ***** Gestion des avatars
    public AvatarResponse getAvatar(String userId) {
        User user = findUserIfExists(userId);
        String avatar = user.getAvatar();

       byte[] avatarData = avatarService.loadAvatar(avatar);
       int index = avatar.lastIndexOf('.');
       String extension = avatar.substring(index + 1);
       if (extension.equalsIgnoreCase("jpg")) {
        extension = "jpeg";
       }

       return new AvatarResponse(extension, avatarData);
    }

    public UserResponse updateAvatar(String userId, MultipartFile file) {
        User user = findUserIfExists(userId);
        String oldAvatar = user.getAvatar();
        String newAvatar = avatarService.saveUploadedFile(file);

        user.setAvatar(newAvatar);
        try {
            user = userRepository.save(user);
        } catch(RuntimeException e) {
            avatarService.deleteAvatar(newAvatar);
            throw e;
        }

        avatarService.deleteAvatar(oldAvatar);
        return UserResponse.from(user);
    }

    public void removeAvatar(String userId) {
        User user = findUserIfExists(userId);
        String avatar = user.getAvatar();

        if (avatar != null) {
            user.setAvatar(null);
            user = userRepository.save(user);
            avatarService.deleteAvatar(avatar);
        }
    }

    public List<PublicUserResponse> findAllSellers(List<String> ids) {
        if (ids.isEmpty() || ids.size() > 50) {
         throw new InvalidRequestException();
        }


        List<User> sellers = userRepository.findAllById(ids);
        List<PublicUserResponse> publicSellerInfos = new ArrayList<PublicUserResponse>();


        for (User seller : sellers) {
            publicSellerInfos.add(new PublicUserResponse(seller.getId(), seller.getName(), seller.getAvatar(), seller.getRole()));
        }

        return  publicSellerInfos;
    }


    //#endregion
}
