package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BookingModel {
    public long   id, rentalId, userId;
    public long   checkIn, checkOut;
    public double totalPrice;
    public String status;
}

// ── Event ───────────────────────────────────────────────────
