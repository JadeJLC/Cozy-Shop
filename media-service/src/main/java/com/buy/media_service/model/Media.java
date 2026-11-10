package com.buy.media_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
@Document(collection = "media")
public class Media {
    @Id 
    private String id;
    @Field 
    private String imagePath;
    @Field @Indexed 
    private String productId;
}
