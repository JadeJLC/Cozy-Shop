package com.buy.user_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.buy.user_service.exception.GlobalExceptionHandler;

@Component 
public class UserEventPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;
     private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    UserEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    void publishUserDeleted(String userId) {
        try {
         kafkaTemplate.send("user.deleted", userId, userId);
        } catch (Exception e) {
         log.error("Erreur Kafka : ", e);
        }
       
    }
}
