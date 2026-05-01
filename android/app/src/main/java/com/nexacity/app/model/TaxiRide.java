package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TaxiRide {
    public long   id, passengerId, driverId;
    public String status, carClass, fromAddress, toAddress;
    public double fromLat, fromLng, toLat, toLng;
    public double estimatedPrice, finalPrice;
    public double distanceKm;
    public int    durationSeconds;
    public UserModel driver;
    public long   createdAt;
}
