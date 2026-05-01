package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CommentModel {
    public long   id, postId, authorId, parentCommentId;
    public String text;
    public int    likeCount;
    public UserModel author;
    public long   createdAt;
}
