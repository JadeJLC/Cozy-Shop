package com.buy.product_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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

import com.buy.product_service.dto.ProductCreationRequest;
import com.buy.product_service.dto.ProductResponse;
import com.buy.product_service.dto.UpdateProductRequest;
import com.buy.product_service.service.ProductService;

import jakarta.validation.Valid;

@RestController  @RequestMapping ("/products")
public class ProductController {
    private final ProductService productService;

    public  ProductController(ProductService productService) {
        this.productService = productService;
    }
     
    @PreAuthorize("hasRole('SELLER')") 
    @PostMapping 
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createNewProduct(Authentication authentication, @Valid @RequestBody ProductCreationRequest request) {
        return productService.createProduct(authentication.getName(), request);
    }

    @PreAuthorize("hasRole('SELLER')") 
    @PutMapping("/{id}")
    public  ProductResponse updateProduct(Authentication authentication, @PathVariable String id, @Valid @RequestBody UpdateProductRequest request) {
        return productService.updateProduct(authentication.getName(), id, request);
    }

    @PreAuthorize("hasRole('SELLER')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(Authentication authentication, @PathVariable String id) {
        productService.deleteProduct(authentication.getName(), id);
    }

    @GetMapping
    public List<ProductResponse> getAllProducts(@RequestParam(required = false) String userId) {
        if (userId != null) {
            return productService.getProductsByUserId(userId);
        }
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable String id) {
        return productService.getProduct(id);
    }

}
