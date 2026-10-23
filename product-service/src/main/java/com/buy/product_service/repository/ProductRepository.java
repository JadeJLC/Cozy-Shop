package com.buy.product_service.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.buy.product_service.model.Product;

/**
 * Repository basé sur MongoDB gérant les fonctionnalités de base (findByID, save, insert, etc)
 * Appelé par les services associés pour agir sur la collection "products"
 */
public interface ProductRepository extends MongoRepository<Product,String> {
    boolean existsByNameAndDescriptionAndUserId(String name, String description, String userId);
    Product findByUserId(String userId);
    
}
