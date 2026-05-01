package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TaxiEstimate {
    public List<TaxiClassPrice> classes;
    public double distanceKm;
    public int    durationSeconds;
    public String polyline;
}
