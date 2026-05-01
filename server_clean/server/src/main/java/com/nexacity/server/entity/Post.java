package com.nexacity.server.entity;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @Entity @Table(name="posts")
public class Post {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long userId;
    public String content, mediaUrl, type;
    public int likesCount = 0, commentsCount = 0;
    public LocalDateTime createdAt = LocalDateTime.now();
}