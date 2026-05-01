package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="posts")
public class PostEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long userId;
    public String content, mediaUrls, type;
    public int likesCount, commentsCount, sharesCount;
    public boolean isLiked;
    public long createdAt;
}