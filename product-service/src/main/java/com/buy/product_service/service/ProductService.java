package com.buy.product_service.service;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.buy.product_service.dto.ProductCreationRequest;
import com.buy.product_service.dto.ProductResponse;
import com.buy.product_service.dto.UpdateProductRequest;
import com.buy.product_service.exception.ProductAlreadyExistsException;
import com.buy.product_service.exception.ProductIsNotYoursException;
import com.buy.product_service.exception.ProductNotFoundException;
import com.buy.product_service.model.Product;
import com.buy.product_service.repository.ProductRepository;

@Service 
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductEventPublisher productEventPublisher;

    public ProductService(ProductRepository productRepository, ProductEventPublisher productEventPublisher) {
        this.productRepository = productRepository;
        this.productEventPublisher = productEventPublisher;
    }

    private Product findProductIfExists(String id) {
        Optional<Product> product = productRepository.findById(id);
        if (product.isEmpty()) {
            throw new ProductNotFoundException();
        }

        return product.get();
    }

    public ProductResponse createProduct(String userId, ProductCreationRequest request) {
        if (productRepository.existsByNameAndDescriptionAndUserId(request.name(), request.description(), userId)) {
            throw new ProductAlreadyExistsException();
        }

        Product product = new Product();
            product.setName(request.name());
            product.setDescription(request.description());
            product.setPrice(request.price());
            product.setQuantity(request.quantity());
            product.setUserId(userId);

        product = productRepository.save(product);
        
        return ProductResponse.from(product);
    }

    public ProductResponse getProduct(String productID) {
        Product product = findProductIfExists(productID);
        
        return  ProductResponse.from(product);
    }

    public ProductResponse updateProduct(String userId, String productId, UpdateProductRequest request) {
        Product product = findProductIfExists(productId);

        if (!product.getUserId().equals(userId)) {
            throw new ProductIsNotYoursException();
        }

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());

        product = productRepository.save(product);

        return ProductResponse.from(product);
    }

    public List<ProductResponse> getAllProducts() {
        List<Product> rawList = productRepository.findAll();
        List<ProductResponse> productList = new ArrayList<>();

        for (Product product : rawList) {
            productList.add(ProductResponse.from(product));
        }

        return productList;
    }

    public List<ProductResponse> getProductsByUserId(String userId) {
        return productRepository.findByUserId(userId).stream()
                .map(ProductResponse::from)
                .toList();
    }

    public void deleteProduct(String userId, String productId) {
        Product product = findProductIfExists(productId);

        if (!product.getUserId().equals(userId)) {
            throw new ProductIsNotYoursException();
        }

        productRepository.delete(product);
        productEventPublisher.publishProductDeleted(productId);
    }
    
}
