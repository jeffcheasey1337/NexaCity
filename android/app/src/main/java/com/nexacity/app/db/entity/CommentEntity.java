package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="comments")
public class CommentEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long postId, userId;
    public String content, authorName, authorAvatar;
    public int likesCount;
    public long createdAt;
}