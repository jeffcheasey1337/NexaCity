package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SendMessageRequest {
    public String text, mediaUrl, type;
    public SendMessageRequest(String t) { text = t; type = "TEXT"; }
}

// ── Notifications ────────────────────────────────────────────
