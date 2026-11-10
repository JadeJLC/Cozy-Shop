package com.buy.product_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component 
public class ProductEventPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;
     private static final Logger log = LoggerFactory.getLogger(ProductEventPublisher.class);

    ProductEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    void publishProductDeleted(String productId) {
        try {
         kafkaTemplate.send("product.deleted", productId, productId).whenComplete((result, ex) -> {
                if (ex != null) log.error("Envoi Kafka échoué pour {}", productId, ex);
            });
        } catch (Exception e) {
         log.error("Erreur Kafka : ", e);
        }
    }

}
