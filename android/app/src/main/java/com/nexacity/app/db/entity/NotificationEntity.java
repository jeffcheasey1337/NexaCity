package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="notifications")
public class NotificationEntity {
    @PrimaryKey(autoGenerate=true) public long id; public long serverId;
    public long userId;
    public String title, body, imageUrl, type, deepLink;
    public boolean isRead;
    public long createdAt;
}