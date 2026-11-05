package com.buy.media_service.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.buy.media_service.dto.ImageReponse;
import com.buy.media_service.dto.MediaResponse;
import com.buy.media_service.service.MediaService;

@RestController @RequestMapping ("/media")
public class MediaController {
    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @GetMapping("/product/{id}")
    public List<MediaResponse> getProductMedia(@PathVariable ("id") String productId) {
        return mediaService.getProductMedias(productId);
    }
    
    @GetMapping("/{id}")
    public ImageReponse getMediaFromId(@PathVariable String id) {
        return mediaService.getFile(id);
    }

    @DeleteMapping("/{id}") 
    public void deleteMedia(Authentication authentication, @PathVariable String id) {
        mediaService.deleteImage(authentication.getName(), id);
    }

    @PostMapping (value = "/{id}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE) 
    public MediaResponse addMedia(Authentication authentication, @RequestParam ("file") MultipartFile file, @PathVariable ("id") String productId) {
        return mediaService.uploadMedia(authentication.getName(), productId, file);
    }
    
}
