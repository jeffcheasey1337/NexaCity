package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RentalBookingRequest {
    public long   checkIn, checkOut;
    public String paymentMethod;
    public int    guests;
}
