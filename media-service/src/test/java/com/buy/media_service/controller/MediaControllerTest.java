package com.buy.media_service.controller;

import com.buy.media_service.dto.ImageResponse;
import com.buy.media_service.dto.MediaResponse;
import com.buy.media_service.service.MediaService;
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
public class MediaControllerTest {

    private static final String USER_ID = "seller1";
    private static final String PRODUCT_ID = "prod1";
    private static final String MEDIA_ID = "media1";

    @Mock
    private MediaService mediaService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private MediaController mediaController;

    @Test
    @DisplayName("getProductMedia - Controller")
    void getProductMediaTest() {
        List<MediaResponse> expected = List.of(new MediaResponse(MEDIA_ID, PRODUCT_ID, "/media/media1/file"));
        Mockito.when(mediaService.getProductMedias(PRODUCT_ID)).thenReturn(expected);

        Assertions.assertEquals(expected, mediaController.getProductMedia(PRODUCT_ID));
        Mockito.verify(mediaService).getProductMedias(PRODUCT_ID);
    }

    @Test
    @DisplayName("getMediaFromId - renvoie les octets avec le bon content-type")
    void getMediaFromIdTest() {
        byte[] bytes = new byte[]{1, 2, 3};
        Mockito.when(mediaService.getFile(MEDIA_ID)).thenReturn(new ImageResponse("png", bytes));

        ResponseEntity<byte[]> result = mediaController.getMediaFromId(MEDIA_ID);

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertEquals(MediaType.IMAGE_PNG, result.getHeaders().getContentType());
        Assertions.assertArrayEquals(bytes, result.getBody());
    }

    @Test
    @DisplayName("getMediaFromId - extension jpeg")
    void getMediaFromIdJpegTest() {
        Mockito.when(mediaService.getFile(MEDIA_ID)).thenReturn(new ImageResponse("jpeg", new byte[]{1}));

        Assertions.assertEquals(MediaType.IMAGE_JPEG, mediaController.getMediaFromId(MEDIA_ID).getHeaders().getContentType());
    }

    @Test
    @DisplayName("deleteMedia - Controller")
    void deleteMediaTest() {
        Mockito.when(authentication.getName()).thenReturn(USER_ID);

        mediaController.deleteMedia(authentication, MEDIA_ID);

        Mockito.verify(mediaService).deleteImage(USER_ID, MEDIA_ID);
    }

    @Test
    @DisplayName("addMedia - Controller")
    void addMediaTest() {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        Mockito.when(authentication.getName()).thenReturn(USER_ID);
        MediaResponse expected = new MediaResponse(MEDIA_ID, PRODUCT_ID, "/media/media1/file");
        Mockito.when(mediaService.uploadMedia(USER_ID, PRODUCT_ID, file)).thenReturn(expected);

        MediaResponse result = mediaController.addMedia(authentication, file, PRODUCT_ID);

        Assertions.assertEquals(expected, result);
        Mockito.verify(mediaService).uploadMedia(USER_ID, PRODUCT_ID, file);
    }
}
