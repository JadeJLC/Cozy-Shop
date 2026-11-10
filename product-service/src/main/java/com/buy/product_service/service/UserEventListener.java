package com.buy.product_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.buy.product_service.model.Product;
import com.buy.product_service.repository.ProductRepository;

@Component 
public class UserEventListener {
    private final ProductRepository productRepository;
    private final ProductService productService;

    private static final Logger log = LoggerFactory.getLogger(UserEventListener.class);

    public UserEventListener(ProductRepository productRepository, ProductService productService) {
        this.productRepository = productRepository;
        this.productService = productService;

    }
    @KafkaListener(topics = "user.deleted")
        public void onUserDeleted(String userId) { 
            try {
                 List<Product> products = productRepository.findByUserId(userId);

            for (Product product : products) {
                try {
                    productService.deleteProduct(userId, product.getId());                    
                } catch (Exception e) {
                   log.error("Suppression échouée pour le produit {} ({})", product.getName(), product.getId(), e);
                }
               
            }
                
            } catch (Exception e) {
                log.error("Erreur Kafka : ", e);
            }
           
        }
}
