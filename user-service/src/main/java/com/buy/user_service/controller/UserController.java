package com.buy.user_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.buy.user_service.dto.AvatarResponse;
import com.buy.user_service.dto.PublicUserResponse;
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

    @GetMapping ("/{id}/avatar")
    public ResponseEntity<byte[]> getUserAvatar(@PathVariable String id) {
        AvatarResponse avatarResponse = userService.getAvatar(id);

        MediaType content = MediaType.parseMediaType("image/" + avatarResponse.extension());

        return ResponseEntity.status(HttpStatus.OK).contentType(content).body(avatarResponse.rawData());
    }

    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE) 
    public UserResponse addAvatar(Authentication authentication, @RequestParam("file") MultipartFile file) {
        return  userService.updateAvatar(authentication.getName(), file);
    }

    @DeleteMapping("/me/avatar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAvatar(Authentication authentication) {
        userService.removeAvatar(authentication.getName());
    }

    @GetMapping ("/public") List<PublicUserResponse> getSellersById(@RequestParam("ids") List<String> ids){

       return userService.findAllSellers(ids);

    }

}
