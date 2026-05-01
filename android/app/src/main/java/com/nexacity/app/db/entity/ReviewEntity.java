package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="reviews")
public class ReviewEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long userId, targetId;
    public String targetType, comment, authorName, authorAvatar;
    public float rating;
    public long createdAt;
}