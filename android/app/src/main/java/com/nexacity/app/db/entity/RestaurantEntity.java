package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="restaurants")
public class RestaurantEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String name, description, imageUrl, cuisineType, address;
    public double latitude, longitude, minOrder, deliveryFee;
    public int deliveryTime;
    public float rating;
    public boolean isOpen, isActive;
}