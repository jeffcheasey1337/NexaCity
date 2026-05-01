package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EventModel {
    public long   id, organizerId;
    public String title, description, type, imageUrl, bannerUrl;
    public String venue, city, address;
    public double lat, lng, minPrice, maxPrice;
    public int    totalTickets, soldTickets;
    public float  rating;
    public long   eventDate, eventEndDate;
    public boolean isFeatured, isCancelled;
    public List<String> tags, artists;
}
