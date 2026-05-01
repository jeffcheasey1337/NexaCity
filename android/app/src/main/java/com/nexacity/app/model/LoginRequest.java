package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class LoginRequest {
    public String email, password;
    public LoginRequest(String e, String p) { email = e; password = p; }
}
