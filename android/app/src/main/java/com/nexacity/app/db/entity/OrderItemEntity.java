package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="order_items")
public class OrderItemEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long orderId, productId;
    public String productName, productImage;
    public double price;
    public int quantity;
}