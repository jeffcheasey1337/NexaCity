package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AuthResult {
    public String accessToken;
    public String refreshToken;
    public UserModel user;
}
