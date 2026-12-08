package com.buy.user_service.service;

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
public class UserEventPublisherTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Test
    @DisplayName("publishUserDeleted - envoie l'id sur le topic user.deleted")
    void publishUserDeletedTest() {
        Mockito.when(kafkaTemplate.send("user.deleted", "u1", "u1"))
                .thenReturn(CompletableFuture.completedFuture(null));

        new UserEventPublisher(kafkaTemplate).publishUserDeleted("u1");

        Mockito.verify(kafkaTemplate).send("user.deleted", "u1", "u1");
    }

    @Test
    @DisplayName("publishUserDeleted - un echec asynchrone d'envoi ne propage pas d'exception")
    void publishUserDeletedAsyncFailureTest() {
        Mockito.when(kafkaTemplate.send("user.deleted", "u1", "u1"))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("Kafka down")));

        Assertions.assertDoesNotThrow(() -> new UserEventPublisher(kafkaTemplate).publishUserDeleted("u1"));
    }

    @Test
    @DisplayName("publishUserDeleted - une exception synchrone de Kafka ne propage pas d'exception")
    void publishUserDeletedSyncFailureTest() {
        Mockito.when(kafkaTemplate.send("user.deleted", "u1", "u1")).thenThrow(new RuntimeException("Kafka down"));

        Assertions.assertDoesNotThrow(() -> new UserEventPublisher(kafkaTemplate).publishUserDeleted("u1"));
    }
}
