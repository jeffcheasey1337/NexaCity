package com.nexacity.app.db.entity;
import androidx.room.*;
@Entity(tableName="cart")
public class CartEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long userId, productId, restaurantId;
    public String productName, productImage;
    public double price, unitPrice;
    public int quantity;
    public long addedAt;
}