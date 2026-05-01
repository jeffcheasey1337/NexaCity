package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BookRideRequest {
    public double fromLat, fromLng, toLat, toLng;
    public String fromAddress, toAddress, carClass;
}
