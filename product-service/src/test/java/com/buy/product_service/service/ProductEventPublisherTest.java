package com.buy.product_service.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.concurrent.CompletableFuture;

@ExtendWith(MockitoExtension.class)
public class ProductEventPublisherTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Test
    @DisplayName("publishProductDeleted - envoie l'id sur le topic product.deleted")
    void publishProductDeletedTest() {
        Mockito.when(kafkaTemplate.send("product.deleted", "p1", "p1"))
                .thenReturn(CompletableFuture.completedFuture(null));

        new ProductEventPublisher(kafkaTemplate).publishProductDeleted("p1");

        Mockito.verify(kafkaTemplate).send("product.deleted", "p1", "p1");
    }

    @Test
    @DisplayName("publishProductDeleted - un echec asynchrone d'envoi ne propage pas d'exception")
    void publishProductDeletedAsyncFailureTest() {
        Mockito.when(kafkaTemplate.send("product.deleted", "p1", "p1"))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("Kafka down")));

        Assertions.assertDoesNotThrow(() -> new ProductEventPublisher(kafkaTemplate).publishProductDeleted("p1"));
    }

    @Test
    @DisplayName("publishProductDeleted - une exception synchrone de Kafka ne propage pas d'exception")
    void publishProductDeletedSyncFailureTest() {
        Mockito.when(kafkaTemplate.send("product.deleted", "p1", "p1")).thenThrow(new RuntimeException("Kafka down"));

        Assertions.assertDoesNotThrow(() -> new ProductEventPublisher(kafkaTemplate).publishProductDeleted("p1"));
    }
}
