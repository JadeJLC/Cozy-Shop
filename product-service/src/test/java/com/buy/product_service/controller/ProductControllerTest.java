package com.buy.product_service.controller;

import com.buy.product_service.dto.ProductCreationRequest;
import com.buy.product_service.dto.ProductResponse;
import com.buy.product_service.dto.UpdateProductRequest;
import com.buy.product_service.service.ProductService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class ProductControllerTest {

    private static final String USER_ID = "seller1";
    private static final String PRODUCT_ID = "prod1";

    @Mock
    private ProductService productService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ProductController productController;

    private ProductResponse createResponse() {
        return new ProductResponse(PRODUCT_ID, "Chaise", "Une chaise", 49.9, 3, USER_ID);
    }

    @Test
    @DisplayName("createNewProduct - Controller")
    void createNewProductTest() {
        Mockito.when(authentication.getName()).thenReturn(USER_ID);
        ProductCreationRequest request = new ProductCreationRequest("Chaise", "Une chaise", 49.9, 3);
        ProductResponse expected = createResponse();
        Mockito.when(productService.createProduct(USER_ID, request)).thenReturn(expected);

        ProductResponse result = productController.createNewProduct(authentication, request);

        Assertions.assertEquals(expected, result);
        Mockito.verify(productService).createProduct(USER_ID, request);
    }

    @Test
    @DisplayName("updateProduct - Controller")
    void updateProductTest() {
        Mockito.when(authentication.getName()).thenReturn(USER_ID);
        UpdateProductRequest request = new UpdateProductRequest("Chaise", "Une chaise", 59.9, 5);
        ProductResponse expected = createResponse();
        Mockito.when(productService.updateProduct(USER_ID, PRODUCT_ID, request)).thenReturn(expected);

        ProductResponse result = productController.updateProduct(authentication, PRODUCT_ID, request);

        Assertions.assertEquals(expected, result);
        Mockito.verify(productService).updateProduct(USER_ID, PRODUCT_ID, request);
    }

    @Test
    @DisplayName("deleteProduct - Controller")
    void deleteProductTest() {
        Mockito.when(authentication.getName()).thenReturn(USER_ID);

        productController.deleteProduct(authentication, PRODUCT_ID);

        Mockito.verify(productService).deleteProduct(USER_ID, PRODUCT_ID);
    }

    @Test
    @DisplayName("getAllProducts sans filtre - renvoie tous les produits")
    void getAllProductsWithoutFilterTest() {
        List<ProductResponse> expected = List.of(createResponse());
        Mockito.when(productService.getAllProducts()).thenReturn(expected);

        List<ProductResponse> result = productController.getAllProducts(null);

        Assertions.assertEquals(expected, result);
        Mockito.verify(productService, Mockito.never()).getProductsByUserId(Mockito.any());
    }

    @Test
    @DisplayName("getAllProducts avec userId - renvoie les produits du vendeur")
    void getAllProductsWithUserIdTest() {
        List<ProductResponse> expected = List.of(createResponse());
        Mockito.when(productService.getProductsByUserId(USER_ID)).thenReturn(expected);

        List<ProductResponse> result = productController.getAllProducts(USER_ID);

        Assertions.assertEquals(expected, result);
        Mockito.verify(productService, Mockito.never()).getAllProducts();
    }

    @Test
    @DisplayName("getProductById - Controller")
    void getProductByIdTest() {
        ProductResponse expected = createResponse();
        Mockito.when(productService.getProduct(PRODUCT_ID)).thenReturn(expected);

        Assertions.assertEquals(expected, productController.getProductById(PRODUCT_ID));
        Mockito.verify(productService).getProduct(PRODUCT_ID);
    }
}
