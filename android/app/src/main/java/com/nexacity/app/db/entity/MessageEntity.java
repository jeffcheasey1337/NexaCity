package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="messages")
public class MessageEntity {
    @PrimaryKey(autoGenerate=true) public long id; public long serverId;
    public long chatId, senderId;
    public String text, mediaUrl, type;
    public boolean isRead;
    public long createdAt;
}