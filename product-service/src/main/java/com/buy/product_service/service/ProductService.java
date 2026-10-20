package com.buy.product_service.service;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.buy.product_service.repository.ProductRepository;

public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    
}
