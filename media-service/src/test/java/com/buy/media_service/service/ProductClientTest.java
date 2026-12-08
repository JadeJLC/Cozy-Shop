package com.buy.media_service.service;

import com.buy.media_service.dto.ProductInfo;
import com.buy.media_service.exception.ProductNotFoundException;
import com.buy.media_service.exception.ProductServiceUnavailableException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * Teste ProductClient contre un faux product-service (HttpServer du JDK, aucune dependance supplementaire).
 */
public class ProductClientTest {

    private HttpServer server;
    private ProductClient client;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);

        server.createContext("/products/ok", exchange -> {
            byte[] body = "{\"userId\":\"seller1\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.createContext("/products/empty", exchange -> {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
        server.createContext("/products/missing", exchange -> {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });
        server.createContext("/products/boom", exchange -> {
            exchange.sendResponseHeaders(500, -1);
            exchange.close();
        });
        server.start();

        client = new ProductClient("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    @DisplayName("getProductInfo d'un produit existant - renvoie le userId du proprietaire")
    void getProductInfoValidTest() {
        ProductInfo info = client.getProductInfo("ok");

        Assertions.assertEquals("seller1", info.userId());
    }

    @Test
    @DisplayName("getProductInfo d'un produit inexistant (404) - leve ProductNotFoundException")
    void getProductInfoNotFoundTest() {
        Assertions.assertThrows(ProductNotFoundException.class, () -> client.getProductInfo("missing"));
    }

    @Test
    @DisplayName("getProductInfo avec erreur serveur (500) - leve ProductServiceUnavailableException")
    void getProductInfoServerErrorTest() {
        Assertions.assertThrows(ProductServiceUnavailableException.class, () -> client.getProductInfo("boom"));
    }

    @Test
    @DisplayName("getProductInfo avec reponse vide - leve ProductServiceUnavailableException")
    void getProductInfoEmptyBodyTest() {
        Assertions.assertThrows(ProductServiceUnavailableException.class, () -> client.getProductInfo("empty"));
    }

    @Test
    @DisplayName("getProductInfo quand le service est injoignable - leve ProductServiceUnavailableException")
    void getProductInfoUnreachableTest() {
        server.stop(0);

        Assertions.assertThrows(ProductServiceUnavailableException.class, () -> client.getProductInfo("ok"));
    }
}
