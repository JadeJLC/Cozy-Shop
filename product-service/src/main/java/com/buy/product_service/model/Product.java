package com.buy.product_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data 
@Document(collection = "products") 
public class Product {
    @Id 
    private String id;
    @Field 
    private  String name;
    @Field 
    private String description;
    @Field 
    private  Double price;
    @Field 
    private Integer quantity;
    @Field 
    private  String userId;
}
