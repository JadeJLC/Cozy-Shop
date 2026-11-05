package com.buy.media_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.buy.media_service.dto.ProductInfo;
import com.buy.media_service.exception.ProductNotFoundException;
import com.buy.media_service.exception.ProductServiceUnavailableException;

@Component 
public class ProductClient {
    private final RestClient restClient;

    public ProductClient(@Value("${product-service.url}") String productServiceUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);

        this.restClient = RestClient.builder()
            .baseUrl(productServiceUrl)
            .requestFactory(factory)
            .build();
    }

    public ProductInfo getProductInfo(String productId) {
        try {
            ProductInfo productFound = restClient.get().uri("/products/{id}", productId).retrieve().body(ProductInfo.class);
            if (productFound == null) {
                throw new ProductServiceUnavailableException();
            }
            return productFound;            
        } catch (HttpClientErrorException.NotFound nf) {
            throw new ProductNotFoundException();
        } catch (HttpClientErrorException ce){
            throw new RuntimeException();
        } catch (RestClientException rc) {
            throw new ProductServiceUnavailableException();
        }
        
        
    }
    
}
