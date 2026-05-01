package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ProgressRequest {
    public int lessonNumber;
    public int progressPercent;
    public ProgressRequest(int l, int p) { lessonNumber = l; progressPercent = p; }
}

// ── Social ──────────────────────────────────────────────────
