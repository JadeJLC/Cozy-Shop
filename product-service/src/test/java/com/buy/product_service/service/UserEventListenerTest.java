package com.buy.product_service.service;

import com.buy.product_service.model.Product;
import com.buy.product_service.repository.ProductRepository;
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
public class UserEventListenerTest {

    private static final String USER_ID = "seller1";

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private UserEventListener listener;

    private Product createProduct(String id) {
        Product product = new Product();
        product.setId(id);
        product.setName("Produit " + id);
        product.setUserId(USER_ID);
        return product;
    }

    @Test
    @DisplayName("onUserDeleted - supprime tous les produits du vendeur")
    void onUserDeletedValidTest() {
        Mockito.when(productRepository.findByUserId(USER_ID)).thenReturn(List.of(createProduct("p1"), createProduct("p2")));

        listener.onUserDeleted(USER_ID);

        Mockito.verify(productService).deleteProduct(USER_ID, "p1");
        Mockito.verify(productService).deleteProduct(USER_ID, "p2");
    }

    @Test
    @DisplayName("onUserDeleted - un echec sur un produit n'empeche pas la suppression des suivants")
    void onUserDeletedContinuesAfterFailureTest() {
        Mockito.when(productRepository.findByUserId(USER_ID)).thenReturn(List.of(createProduct("p1"), createProduct("p2")));
        Mockito.doThrow(new RuntimeException("boom")).when(productService).deleteProduct(USER_ID, "p1");

        Assertions.assertDoesNotThrow(() -> listener.onUserDeleted(USER_ID));

        Mockito.verify(productService).deleteProduct(USER_ID, "p2");
    }

    @Test
    @DisplayName("onUserDeleted - vendeur sans produit, ne fait rien")
    void onUserDeletedNoProductTest() {
        Mockito.when(productRepository.findByUserId(USER_ID)).thenReturn(Collections.emptyList());

        listener.onUserDeleted(USER_ID);

        Mockito.verifyNoInteractions(productService);
    }

    @Test
    @DisplayName("onUserDeleted - une erreur du repository ne propage pas d'exception")
    void onUserDeletedRepositoryFailureTest() {
        Mockito.when(productRepository.findByUserId(USER_ID)).thenThrow(new RuntimeException("Mongo down"));

        Assertions.assertDoesNotThrow(() -> listener.onUserDeleted(USER_ID));
        Mockito.verifyNoInteractions(productService);
    }
}
