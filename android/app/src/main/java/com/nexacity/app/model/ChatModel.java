package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ChatModel {
    public long   id;
    public List<UserModel> participants;
    public MessageModel lastMessage;
    public int    unreadCount;
    public String type;  // PERSONAL | SUPPORT | ORDER
}
