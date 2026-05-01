package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="tickets")
public class TicketEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long userId, eventId;
    public String status, qrCode;
    public double pricePaid;
    public int quantity;
    public long createdAt;
}