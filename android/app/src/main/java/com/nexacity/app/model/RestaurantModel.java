package com.nexacity.app.model;
import java.util.List;
public class RestaurantModel {
    public long id;
    public String name, description, imageUrl, logoUrl, cuisineType, address;
    public double latitude, longitude, lat, lng, minOrder, minOrderAmount, deliveryFee;
    public int deliveryTime, deliveryTimeMin, deliveryTimeMax;
    public float rating;
    public boolean isOpen, isActive;
    public List<MenuItemModel> menu;
}