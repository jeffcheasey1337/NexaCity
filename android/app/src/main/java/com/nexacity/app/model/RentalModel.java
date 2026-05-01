package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RentalModel {
    public long   id, ownerId;
    public String title, description, type, rentalPeriod;
    public double pricePerNight, pricePerMonth;
    public int    rooms, floor, totalFloors;
    public double areaSqm, lat, lng;
    public String city, address;
    public List<String> amenities, imageUrls;
    public float  rating;
    public int    reviewCount;
    public boolean isAvailable;
}
