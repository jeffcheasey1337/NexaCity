package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class DriverModel {
    public long   id;
    public String name, avatarUrl, carModel, carNumber, carClass;
    public float  rating;
    public double lat, lng;
    public int    distanceMeters;
}

// ── Rental ──────────────────────────────────────────────────
