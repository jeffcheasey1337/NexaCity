package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="events")
public class EventEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String title, description, imageUrl, category, venue, address;
    public double price, latitude, longitude;
    public int totalTickets, availableTickets;
    public float rating;
    public long eventDate, createdAt;
}