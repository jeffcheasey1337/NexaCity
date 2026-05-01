package com.nexacity.app.model;
public class MessageModel {
    public long id, chatId, senderId;
    public String text, mediaUrl, type, senderName, senderAvatarUrl;
    public boolean isRead;
    public UserModel sender;
    public MessageModel replyTo;
    public long createdAt;
}