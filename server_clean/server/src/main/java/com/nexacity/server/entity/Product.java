package com.nexacity.server.entity;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @Entity @Table(name="products")
public class Product {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String title, description, imageUrl, category, brand;
    public double price, oldPrice;
    public int stock, rating, reviewsCount;
    public boolean isActive = true;
    public Long sellerId;
    public LocalDateTime createdAt = LocalDateTime.now();
}