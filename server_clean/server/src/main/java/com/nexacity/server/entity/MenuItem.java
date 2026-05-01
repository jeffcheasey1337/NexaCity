package com.nexacity.server.entity;
import jakarta.persistence.*;
import lombok.Data;
@Data @Entity @Table(name="menu_items")
public class MenuItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long restaurantId;
    public String name, description, imageUrl;
    public double price;
    public int calories, weightGrams;
    public boolean isAvailable = true;
}