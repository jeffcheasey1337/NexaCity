package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RentalRequest {
    public String title, description, type, rentalPeriod, city, address;
    public double pricePerNight, pricePerMonth, lat, lng, areaSqm;
    public int    rooms, floor, totalFloors;
    public List<String> amenities, imageUrls;
}
