package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RefreshRequest {
    public String refreshToken;
    public RefreshRequest(String t) { refreshToken = t; }
}
