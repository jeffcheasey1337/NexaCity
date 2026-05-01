package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RestaurantRequest {
    public String name, description, cuisineType, logoUrl, bannerUrl, address;
    public double minOrderAmount, deliveryFee, lat, lng;
    public int    deliveryTimeMin, deliveryTimeMax;
}

// ── Taxi ────────────────────────────────────────────────────
