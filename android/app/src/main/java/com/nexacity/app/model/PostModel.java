package com.nexacity.app.model;
import java.util.List;
public class PostModel {
    public long id, userId, authorId;
    public String content, text, type, timeAgo;
    public int likesCount, commentsCount, sharesCount, likeCount, commentCount;
    public boolean isLiked, isLikedByMe;
    public long createdAt;
    public UserModel author;
    public List<String> mediaUrls, photos, images;
}