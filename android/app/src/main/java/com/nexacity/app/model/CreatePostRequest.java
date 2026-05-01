package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CreatePostRequest {
    public String text, type;
    public List<String> mediaUrls;
    public boolean isPublic;
}
