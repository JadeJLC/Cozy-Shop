package com.buy.user_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.index.Indexed;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


@Document(collection = "users") 
@Data 
public class User {
    @Id
    private String id;
    @Field 
    private String name;
    @Field @Indexed(unique = true)
    private String email;
    @Field  @ToString.Exclude @EqualsAndHashCode.Exclude
    private String password;
    @Field 
    private Role role;
    @Field 
    private String avatar;

    
    public String getId() { return this.id; }
    public String getName() { return this.name; }
    public String getEmail() { return this.email; }
    public Role getRole() { return this.role; }
    public String getAvatar() { return this.avatar; }
}
