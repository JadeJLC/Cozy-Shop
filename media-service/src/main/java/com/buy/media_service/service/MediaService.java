package com.buy.media_service.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.buy.media_service.dto.MediaResponse;
import com.buy.media_service.dto.ImageResponse;
import com.buy.media_service.dto.ProductInfo;
import com.buy.media_service.exception.MediaNotFoundException;
import com.buy.media_service.exception.ProductIsNotYoursException;
import com.buy.media_service.exception.TooManyImagesException;
import com.buy.media_service.model.Media;
import com.buy.media_service.repository.MediaRepository;

@Service 
public class MediaService {
    private final MediaRepository mediaRepository;
    private final ProductClient productClient;
    private final StorageService storageService;

    @Value ("${max-images-per-product}")
    private long maxImages;
    
    public MediaService(MediaRepository mediaRepository, ProductClient productClient, StorageService storageService) {
        this.mediaRepository = mediaRepository;
        this.productClient = productClient;
        this.storageService = storageService;
    }

    
    public List<MediaResponse> getProductMedias(String productId) {
        List<MediaResponse> finalList = new ArrayList<>();

        List<Media> allMedias =mediaRepository.findAllByProductId(productId);

        for (Media media : allMedias) {
            finalList.add(MediaResponse.from(media));
        }

        return finalList;
    }

    public MediaResponse uploadMedia(String userId, String productId, MultipartFile file) {
        ProductInfo productInfo = productClient.getProductInfo(productId);

        if (!productInfo.userId().equals(userId)) {
            throw new ProductIsNotYoursException();
        }

        if (mediaRepository.countByProductId(productId) >= maxImages) {
            throw new TooManyImagesException(maxImages);
        }

        String mediaName = storageService.saveUploadedFile(file);

        Media media = new Media();
            media.setImagePath(mediaName);
            media.setProductId(productId);

        try {
            media = mediaRepository.save(media);
        } catch(RuntimeException e) {
            storageService.deleteMedia(mediaName);
            throw e;
        }

        return MediaResponse.from(media);
    }

    private Media findMediaIfExists(String mediaId) {
        Optional<Media> media = mediaRepository.findById(mediaId);
        if (media.isEmpty()) {
            throw new MediaNotFoundException();
        }

        return media.get();
    }

    public ImageResponse getFile(String mediaId) {
        Media media = findMediaIfExists(mediaId);

        String fileName = media.getImagePath();

        byte[] fileData = storageService.loadMedia(fileName);
        int index = fileName.lastIndexOf('.');
        String extension = fileName.substring(index + 1);

        if (extension.equalsIgnoreCase("jpg")) {
            extension = "jpeg";
        }

        return new ImageResponse(extension, fileData);
    }

    public void deleteImage(String userId, String mediaId) {
        Media media = findMediaIfExists(mediaId);

        ProductInfo productInfo = productClient.getProductInfo(media.getProductId());

        if (!productInfo.userId().equals(userId)) {
            throw new ProductIsNotYoursException();
        }

        mediaRepository.delete(media);
        storageService.deleteMedia(media.getImagePath());
    }


}
