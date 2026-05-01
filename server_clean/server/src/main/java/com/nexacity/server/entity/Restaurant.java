package com.nexacity.server.entity;
import jakarta.persistence.*;
import lombok.Data;
@Data @Entity @Table(name="restaurants")
public class Restaurant {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String name, description, imageUrl, logoUrl, cuisineType, address;
    public double latitude, longitude, minOrder, deliveryFee, rating;
    public int deliveryTimeMin, deliveryTimeMax;
    public boolean isOpen = true, isActive = true;
}