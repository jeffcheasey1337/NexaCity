package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ReviewModel {
    public long   id, authorId, targetId;
    public String targetType, text;
    public float  rating;
    public List<String> images;
    public int    likeCount;
    public UserModel author;
    public long   createdAt;
}
