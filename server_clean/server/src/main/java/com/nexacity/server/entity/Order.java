package com.nexacity.server.entity;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @Entity @Table(name="orders")
public class Order {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long userId, restaurantId;
    public String status, type, paymentMethod, deliveryAddress;
    public double totalAmount;
    public LocalDateTime createdAt = LocalDateTime.now();
}