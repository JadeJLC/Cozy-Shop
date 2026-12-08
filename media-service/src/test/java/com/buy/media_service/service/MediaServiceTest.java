package com.buy.media_service.service;

import com.buy.media_service.dto.ImageResponse;
import com.buy.media_service.dto.MediaResponse;
import com.buy.media_service.dto.ProductInfo;
import com.buy.media_service.exception.MediaNotFoundException;
import com.buy.media_service.exception.ProductIsNotYoursException;
import com.buy.media_service.exception.TooManyImagesException;
import com.buy.media_service.model.Media;
import com.buy.media_service.repository.MediaRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class MediaServiceTest {

    private static final String USER_ID = "seller1";
    private static final String OTHER_USER_ID = "seller2";
    private static final String PRODUCT_ID = "prod1";
    private static final String MEDIA_ID = "media1";

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private ProductClient productClient;

    @Mock
    private StorageService storageService;

    @InjectMocks
    private MediaService mediaService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(mediaService, "maxImages", 5L);
    }

    private Media createMedia(String id, String imagePath) {
        Media media = new Media();
        media.setId(id);
        media.setProductId(PRODUCT_ID);
        media.setImagePath(imagePath);
        return media;
    }

    // --- getProductMedias ---

    @Test
    @DisplayName("Recuperation des medias d'un produit - Service")
    void getProductMediasTest() {
        Mockito.when(mediaRepository.findAllByProductId(PRODUCT_ID)).thenReturn(List.of(
                createMedia("m1", "a.png"), createMedia("m2", "b.jpg")));

        List<MediaResponse> result = mediaService.getProductMedias(PRODUCT_ID);

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("m1", result.get(0).id());
        Assertions.assertEquals("/media/m1/file", result.get(0).imagePath());
        Assertions.assertEquals(PRODUCT_ID, result.get(1).productId());
    }

    @Test
    @DisplayName("Recuperation des medias d'un produit sans image - liste vide")
    void getProductMediasEmptyTest() {
        Mockito.when(mediaRepository.findAllByProductId(PRODUCT_ID)).thenReturn(Collections.emptyList());

        Assertions.assertTrue(mediaService.getProductMedias(PRODUCT_ID).isEmpty());
    }

    // --- uploadMedia ---

    @Test
    @DisplayName("Upload d'une image valide - sauvegarde le fichier et enregistre le media")
    void uploadMediaValidTest() {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        Mockito.when(productClient.getProductInfo(PRODUCT_ID)).thenReturn(new ProductInfo(USER_ID));
        Mockito.when(mediaRepository.countByProductId(PRODUCT_ID)).thenReturn(2L);
        Mockito.when(storageService.saveUploadedFile(file)).thenReturn("new.png");
        Mockito.when(mediaRepository.save(Mockito.any(Media.class))).thenAnswer(invocation -> {
            Media arg = invocation.getArgument(0);
            Assertions.assertEquals("new.png", arg.getImagePath());
            Assertions.assertEquals(PRODUCT_ID, arg.getProductId());
            arg.setId(MEDIA_ID);
            return arg;
        });

        MediaResponse response = mediaService.uploadMedia(USER_ID, PRODUCT_ID, file);

        Assertions.assertEquals(MEDIA_ID, response.id());
        Assertions.assertEquals(PRODUCT_ID, response.productId());
        Assertions.assertEquals("/media/media1/file", response.imagePath());
        Mockito.verify(storageService, Mockito.never()).deleteMedia(Mockito.any());
    }

    @Test
    @DisplayName("Upload sur le produit d'un autre vendeur - leve ProductIsNotYoursException")
    void uploadMediaNotYoursTest() {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        Mockito.when(productClient.getProductInfo(PRODUCT_ID)).thenReturn(new ProductInfo(OTHER_USER_ID));

        Assertions.assertThrows(ProductIsNotYoursException.class, () -> mediaService.uploadMedia(USER_ID, PRODUCT_ID, file));

        Mockito.verifyNoInteractions(storageService);
        Mockito.verify(mediaRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Upload quand la limite d'images est atteinte - leve TooManyImagesException")
    void uploadMediaTooManyImagesTest() {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        Mockito.when(productClient.getProductInfo(PRODUCT_ID)).thenReturn(new ProductInfo(USER_ID));
        Mockito.when(mediaRepository.countByProductId(PRODUCT_ID)).thenReturn(5L);

        Assertions.assertThrows(TooManyImagesException.class, () -> mediaService.uploadMedia(USER_ID, PRODUCT_ID, file));

        Mockito.verifyNoInteractions(storageService);
        Mockito.verify(mediaRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Upload - si l'enregistrement en base echoue, supprime le fichier et propage l'erreur")
    void uploadMediaSaveFailsRollsBackFileTest() {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        Mockito.when(productClient.getProductInfo(PRODUCT_ID)).thenReturn(new ProductInfo(USER_ID));
        Mockito.when(mediaRepository.countByProductId(PRODUCT_ID)).thenReturn(0L);
        Mockito.when(storageService.saveUploadedFile(file)).thenReturn("new.png");
        Mockito.when(mediaRepository.save(Mockito.any(Media.class))).thenThrow(new RuntimeException("DB error"));

        Assertions.assertThrows(RuntimeException.class, () -> mediaService.uploadMedia(USER_ID, PRODUCT_ID, file));

        Mockito.verify(storageService).deleteMedia("new.png");
    }

    // --- getFile ---

    @Test
    @DisplayName("Recuperation du fichier d'un media png - Service")
    void getFilePngTest() {
        byte[] bytes = new byte[]{1, 2};
        Mockito.when(mediaRepository.findById(MEDIA_ID)).thenReturn(Optional.of(createMedia(MEDIA_ID, "a.png")));
        Mockito.when(storageService.loadMedia("a.png")).thenReturn(bytes);

        ImageResponse response = mediaService.getFile(MEDIA_ID);

        Assertions.assertEquals("png", response.extension());
        Assertions.assertArrayEquals(bytes, response.rawData());
    }

    @Test
    @DisplayName("Recuperation du fichier d'un media - normalise l'extension jpg en jpeg")
    void getFileJpgNormalizedToJpegTest() {
        Mockito.when(mediaRepository.findById(MEDIA_ID)).thenReturn(Optional.of(createMedia(MEDIA_ID, "photo.JPG")));
        Mockito.when(storageService.loadMedia("photo.JPG")).thenReturn(new byte[]{1});

        Assertions.assertEquals("jpeg", mediaService.getFile(MEDIA_ID).extension());
    }

    @Test
    @DisplayName("Recuperation du fichier d'un media inexistant - leve MediaNotFoundException")
    void getFileNotFoundTest() {
        Mockito.when(mediaRepository.findById("inconnu")).thenReturn(Optional.empty());

        Assertions.assertThrows(MediaNotFoundException.class, () -> mediaService.getFile("inconnu"));
        Mockito.verifyNoInteractions(storageService);
    }

    // --- deleteImage ---

    @Test
    @DisplayName("Suppression d'une image par le proprietaire du produit - supprime en base puis le fichier")
    void deleteImageValidTest() {
        Media media = createMedia(MEDIA_ID, "a.png");
        Mockito.when(mediaRepository.findById(MEDIA_ID)).thenReturn(Optional.of(media));
        Mockito.when(productClient.getProductInfo(PRODUCT_ID)).thenReturn(new ProductInfo(USER_ID));

        mediaService.deleteImage(USER_ID, MEDIA_ID);

        InOrder inOrder = Mockito.inOrder(mediaRepository, storageService);
        inOrder.verify(mediaRepository).delete(media);
        inOrder.verify(storageService).deleteMedia("a.png");
    }

    @Test
    @DisplayName("Suppression d'une image d'un produit d'un autre vendeur - leve ProductIsNotYoursException")
    void deleteImageNotYoursTest() {
        Mockito.when(mediaRepository.findById(MEDIA_ID)).thenReturn(Optional.of(createMedia(MEDIA_ID, "a.png")));
        Mockito.when(productClient.getProductInfo(PRODUCT_ID)).thenReturn(new ProductInfo(OTHER_USER_ID));

        Assertions.assertThrows(ProductIsNotYoursException.class, () -> mediaService.deleteImage(USER_ID, MEDIA_ID));

        Mockito.verify(mediaRepository, Mockito.never()).delete(Mockito.any());
        Mockito.verifyNoInteractions(storageService);
    }

    @Test
    @DisplayName("Suppression d'une image inexistante - leve MediaNotFoundException")
    void deleteImageNotFoundTest() {
        Mockito.when(mediaRepository.findById("inconnu")).thenReturn(Optional.empty());

        Assertions.assertThrows(MediaNotFoundException.class, () -> mediaService.deleteImage(USER_ID, "inconnu"));
        Mockito.verifyNoInteractions(productClient);
    }
}
