package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ReviewRequest {
    public String targetType, text;
    public long   targetId, orderId;
    public float  rating;
    public List<String> images;
}

// ── Chat ────────────────────────────────────────────────────
