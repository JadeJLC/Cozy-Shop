package com.buy.media_service.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.buy.media_service.model.Media;

public interface MediaRepository extends MongoRepository<Media, String>{

    List<Media> findAllByProductId(String productId);
    long deleteAllByProductId(String productId);
    long countByProductId(String productId);
    
}
