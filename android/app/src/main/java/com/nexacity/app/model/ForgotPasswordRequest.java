package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ForgotPasswordRequest {
    public String email;
    public ForgotPasswordRequest(String e) { email = e; }
}

// ── User ────────────────────────────────────────────────────
