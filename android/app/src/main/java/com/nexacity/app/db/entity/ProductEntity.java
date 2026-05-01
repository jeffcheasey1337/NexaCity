package com.nexacity.app.db.entity;
import androidx.room.*;
@Entity(tableName="products")
public class ProductEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long categoryId;
    public String name, description, imageUrl, unit;
    public double price, discountPrice;
    public int stock; public float rating; public boolean isActive; public long createdAt;
    public static ProductEntity fromModel(com.nexacity.app.model.ProductModel p) {
        ProductEntity e = new ProductEntity();
        e.id = p.id; e.name = p.name; e.price = p.price;
        e.imageUrl = p.imageUrl; e.categoryId = p.categoryId;
        e.description = p.description; e.rating = p.rating;
        return e;
    }
}