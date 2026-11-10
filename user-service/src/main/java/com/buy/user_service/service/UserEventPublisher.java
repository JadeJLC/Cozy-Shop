package com.buy.user_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component 
public class UserEventPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;
     private static final Logger log = LoggerFactory.getLogger(UserEventPublisher.class);

    UserEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    void publishUserDeleted(String userId) {
        try {
            kafkaTemplate.send("user.deleted", userId, userId).whenComplete((result, ex) -> {
                if (ex != null) log.error("Envoi Kafka échoué pour {}", userId, ex);
            });
        } catch (Exception e) {
         log.error("Erreur Kafka : ", e);
        }
       
    }
}
