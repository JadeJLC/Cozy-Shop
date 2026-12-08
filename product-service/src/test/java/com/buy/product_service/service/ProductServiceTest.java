package com.buy.product_service.service;

import com.buy.product_service.dto.ProductCreationRequest;
import com.buy.product_service.dto.ProductResponse;
import com.buy.product_service.dto.UpdateProductRequest;
import com.buy.product_service.exception.ProductAlreadyExistsException;
import com.buy.product_service.exception.ProductIsNotYoursException;
import com.buy.product_service.exception.ProductNotFoundException;
import com.buy.product_service.model.Product;
import com.buy.product_service.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    private static final String USER_ID = "seller1";
    private static final String OTHER_USER_ID = "seller2";
    private static final String PRODUCT_ID = "prod1";
    private static final String INVALID_ID = "inconnu";

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductEventPublisher productEventPublisher;

    @InjectMocks
    private ProductService productService;

    private Product createProduct(String id, String userId) {
        Product product = new Product();
        product.setId(id);
        product.setName("Chaise");
        product.setDescription("Une chaise en bois");
        product.setPrice(49.9);
        product.setQuantity(3);
        product.setUserId(userId);
        return product;
    }

    // --- createProduct ---

    @Test
    @DisplayName("Creation d'un produit valide - Service")
    void createProductValidTest() {
        ProductCreationRequest request = new ProductCreationRequest("Chaise", "Une chaise en bois", 49.9, 3);

        Mockito.when(productRepository.existsByNameAndDescriptionAndUserId("Chaise", "Une chaise en bois", USER_ID)).thenReturn(false);
        Mockito.when(productRepository.save(Mockito.any(Product.class))).thenAnswer(invocation -> {
            Product arg = invocation.getArgument(0);
            Assertions.assertEquals(USER_ID, arg.getUserId());
            arg.setId(PRODUCT_ID);
            return arg;
        });

        ProductResponse response = productService.createProduct(USER_ID, request);

        Assertions.assertEquals(PRODUCT_ID, response.id());
        Assertions.assertEquals("Chaise", response.name());
        Assertions.assertEquals("Une chaise en bois", response.description());
        Assertions.assertEquals(49.9, response.price());
        Assertions.assertEquals(3, response.quantity());
        Assertions.assertEquals(USER_ID, response.userId());
    }

    @Test
    @DisplayName("Creation d'un produit deja existant - leve ProductAlreadyExistsException")
    void createProductAlreadyExistsTest() {
        ProductCreationRequest request = new ProductCreationRequest("Chaise", "Une chaise en bois", 49.9, 3);
        Mockito.when(productRepository.existsByNameAndDescriptionAndUserId("Chaise", "Une chaise en bois", USER_ID)).thenReturn(true);

        Assertions.assertThrows(ProductAlreadyExistsException.class, () -> productService.createProduct(USER_ID, request));
        Mockito.verify(productRepository, Mockito.never()).save(Mockito.any());
    }

    // --- getProduct ---

    @Test
    @DisplayName("Recuperation d'un produit existant - Service")
    void getProductValidTest() {
        Product product = createProduct(PRODUCT_ID, USER_ID);
        Mockito.when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));

        ProductResponse response = productService.getProduct(PRODUCT_ID);

        Assertions.assertEquals(PRODUCT_ID, response.id());
        Assertions.assertEquals(USER_ID, response.userId());
    }

    @Test
    @DisplayName("Recuperation d'un produit inexistant - leve ProductNotFoundException")
    void getProductNotFoundTest() {
        Mockito.when(productRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(ProductNotFoundException.class, () -> productService.getProduct(INVALID_ID));
    }

    // --- updateProduct ---

    @Test
    @DisplayName("Mise a jour d'un produit par son proprietaire - Service")
    void updateProductValidTest() {
        Product existing = createProduct(PRODUCT_ID, USER_ID);
        UpdateProductRequest request = new UpdateProductRequest("Table", "Une table", 120.0, 7);

        Mockito.when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(existing));
        Mockito.when(productRepository.save(existing)).thenReturn(existing);

        ProductResponse response = productService.updateProduct(USER_ID, PRODUCT_ID, request);

        Assertions.assertEquals("Table", response.name());
        Assertions.assertEquals("Une table", response.description());
        Assertions.assertEquals(120.0, response.price());
        Assertions.assertEquals(7, response.quantity());
        Mockito.verify(productRepository).save(existing);
    }

    @Test
    @DisplayName("Mise a jour du produit d'un autre vendeur - leve ProductIsNotYoursException")
    void updateProductNotYoursTest() {
        Product existing = createProduct(PRODUCT_ID, OTHER_USER_ID);
        UpdateProductRequest request = new UpdateProductRequest("Table", "Une table", 120.0, 7);
        Mockito.when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(existing));

        Assertions.assertThrows(ProductIsNotYoursException.class, () -> productService.updateProduct(USER_ID, PRODUCT_ID, request));
        Mockito.verify(productRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Mise a jour d'un produit inexistant - leve ProductNotFoundException")
    void updateProductNotFoundTest() {
        UpdateProductRequest request = new UpdateProductRequest("Table", "Une table", 120.0, 7);
        Mockito.when(productRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(ProductNotFoundException.class, () -> productService.updateProduct(USER_ID, INVALID_ID, request));
        Mockito.verify(productRepository, Mockito.never()).save(Mockito.any());
    }

    // --- getAllProducts / getProductsByUserId ---

    @Test
    @DisplayName("Recuperation de tous les produits - Service")
    void getAllProductsTest() {
        Mockito.when(productRepository.findAll()).thenReturn(List.of(
                createProduct("p1", USER_ID), createProduct("p2", OTHER_USER_ID)));

        List<ProductResponse> result = productService.getAllProducts();

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("p1", result.get(0).id());
        Assertions.assertEquals("p2", result.get(1).id());
    }

    @Test
    @DisplayName("Recuperation de tous les produits quand il n'y en a aucun - liste vide")
    void getAllProductsEmptyTest() {
        Mockito.when(productRepository.findAll()).thenReturn(Collections.emptyList());

        Assertions.assertTrue(productService.getAllProducts().isEmpty());
    }

    @Test
    @DisplayName("Recuperation des produits d'un vendeur - Service")
    void getProductsByUserIdTest() {
        Mockito.when(productRepository.findByUserId(USER_ID)).thenReturn(List.of(createProduct("p1", USER_ID)));

        List<ProductResponse> result = productService.getProductsByUserId(USER_ID);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(USER_ID, result.get(0).userId());
    }

    // --- deleteProduct ---

    @Test
    @DisplayName("Suppression d'un produit par son proprietaire - supprime en base puis publie l'evenement")
    void deleteProductValidTest() {
        Product existing = createProduct(PRODUCT_ID, USER_ID);
        Mockito.when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(existing));

        productService.deleteProduct(USER_ID, PRODUCT_ID);

        InOrder inOrder = Mockito.inOrder(productRepository, productEventPublisher);
        inOrder.verify(productRepository).delete(existing);
        inOrder.verify(productEventPublisher).publishProductDeleted(PRODUCT_ID);
    }

    @Test
    @DisplayName("Suppression du produit d'un autre vendeur - leve ProductIsNotYoursException")
    void deleteProductNotYoursTest() {
        Product existing = createProduct(PRODUCT_ID, OTHER_USER_ID);
        Mockito.when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(existing));

        Assertions.assertThrows(ProductIsNotYoursException.class, () -> productService.deleteProduct(USER_ID, PRODUCT_ID));
        Mockito.verify(productRepository, Mockito.never()).delete(Mockito.any());
        Mockito.verifyNoInteractions(productEventPublisher);
    }

    @Test
    @DisplayName("Suppression d'un produit inexistant - leve ProductNotFoundException")
    void deleteProductNotFoundTest() {
        Mockito.when(productRepository.findById(INVALID_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct(USER_ID, INVALID_ID));
        Mockito.verifyNoInteractions(productEventPublisher);
    }
}
