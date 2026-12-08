package com.buy.media_service.service;

import com.buy.media_service.model.Media;
import com.buy.media_service.repository.MediaRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class ProductEventListenerTest {

    private static final String PRODUCT_ID = "prod1";

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private StorageService storageService;

    @InjectMocks
    private ProductEventListener listener;

    private Media createMedia(String id, String path) {
        Media media = new Media();
        media.setId(id);
        media.setImagePath(path);
        media.setProductId(PRODUCT_ID);
        return media;
    }

    @Test
    @DisplayName("onProductDeleted - supprime les medias en base et les fichiers associes")
    void onProductDeletedValidTest() {
        Mockito.when(mediaRepository.findAllByProductId(PRODUCT_ID)).thenReturn(List.of(
                createMedia("m1", "a.png"), createMedia("m2", "b.jpg")));

        listener.onProductDeleted(PRODUCT_ID);

        Mockito.verify(mediaRepository).deleteAllByProductId(PRODUCT_ID);
        Mockito.verify(storageService).deleteMedia("a.png");
        Mockito.verify(storageService).deleteMedia("b.jpg");
    }

    @Test
    @DisplayName("onProductDeleted - un echec de suppression de fichier n'empeche pas les suivants")
    void onProductDeletedContinuesAfterFailureTest() {
        Mockito.when(mediaRepository.findAllByProductId(PRODUCT_ID)).thenReturn(List.of(
                createMedia("m1", "a.png"), createMedia("m2", "b.jpg")));
        Mockito.doThrow(new IllegalStateException("disque")).when(storageService).deleteMedia("a.png");

        Assertions.assertDoesNotThrow(() -> listener.onProductDeleted(PRODUCT_ID));

        Mockito.verify(storageService).deleteMedia("b.jpg");
    }

    @Test
    @DisplayName("onProductDeleted - produit sans media, aucun fichier supprime")
    void onProductDeletedNoMediaTest() {
        Mockito.when(mediaRepository.findAllByProductId(PRODUCT_ID)).thenReturn(Collections.emptyList());

        listener.onProductDeleted(PRODUCT_ID);

        Mockito.verifyNoInteractions(storageService);
    }

    @Test
    @DisplayName("onProductDeleted - une erreur du repository ne propage pas d'exception")
    void onProductDeletedRepositoryFailureTest() {
        Mockito.when(mediaRepository.findAllByProductId(PRODUCT_ID)).thenThrow(new RuntimeException("Mongo down"));

        Assertions.assertDoesNotThrow(() -> listener.onProductDeleted(PRODUCT_ID));
        Mockito.verifyNoInteractions(storageService);
    }
}
