package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AddressModel {
    public long   id;
    public String label, city, street, building, apartment;
    public String entrance, floor, intercomCode, comment;
    public double lat, lng;
    public boolean isDefault;
}

// ── Restaurant ──────────────────────────────────────────────
