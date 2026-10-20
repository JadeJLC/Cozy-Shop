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
    private  double price;
    @Field 
    private int quantity;
    @Field 
    private  String userId;
    
    public String getId() { return this.id; }
    public String getName() { return this.name; }
    public String getDescription() { return this.description; }
    public double getPrice() { return this.price; }
    public int getQuantity() { return this.quantity; }
    public String getUserId() {return  this.userId;}
}
