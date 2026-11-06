package com.buy.media_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.buy.media_service.dto.ImageResponse;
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
    
    @GetMapping("/{id}/file")
    public ResponseEntity<byte[]> getMediaFromId(@PathVariable String id) {
        ImageResponse imageResponse = mediaService.getFile(id);

        MediaType content = MediaType.parseMediaType("image/" + imageResponse.extension());

        return ResponseEntity.status(HttpStatus.OK).contentType(content).body(imageResponse.rawData());
    }

    @PreAuthorize("hasRole('SELLER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}") 
    public void deleteMedia(Authentication authentication, @PathVariable String id) {
        mediaService.deleteImage(authentication.getName(), id);
    }

    @PreAuthorize("hasRole('SELLER')")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping (value = "/product/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE) 
    public MediaResponse addMedia(Authentication authentication, @RequestParam ("file") MultipartFile file, @PathVariable ("id") String productId) {
        return mediaService.uploadMedia(authentication.getName(), productId, file);
    }
    
}
