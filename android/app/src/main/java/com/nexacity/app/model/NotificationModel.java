package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class NotificationModel {
    public long   id, userId;
    public String title, body, imageUrl, type, deepLink;
    public boolean isRead;
    public long   createdAt;
}

// ── Promo ────────────────────────────────────────────────────
