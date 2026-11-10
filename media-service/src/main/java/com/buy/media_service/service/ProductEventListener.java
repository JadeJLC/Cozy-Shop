package com.buy.media_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.buy.media_service.model.Media;
import com.buy.media_service.repository.MediaRepository;


@Component 
public class ProductEventListener {
    private final MediaRepository mediaRepository;
    private final StorageService storageService;

    private static final Logger log = LoggerFactory.getLogger(ProductEventListener.class);

    public ProductEventListener(MediaRepository mediaRepository, StorageService storageService) {
        this.mediaRepository = mediaRepository;
        this.storageService = storageService;

    }
    @KafkaListener(topics = "product.deleted")
        public void onProductDeleted(String productId) { 
            try {
                 List<Media> medias = mediaRepository.findAllByProductId(productId);
                  mediaRepository.deleteAllByProductId(productId);

            for (Media media : medias) {
                try {
                    storageService.deleteMedia(media.getImagePath());
                    
                } catch (Exception e) {
                   log.error("Suppression échouée pour l'image {} ({})", media.getImagePath(), media.getId(), e);
                }
               
            }

           
                
            } catch (Exception e) {
                log.error("Erreur Kafka : ", e);
            }
           
        }
}
