package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TicketModel {
    public long   id, userId, eventId, orderId;
    public String ticketCode, seat, section, status;
    public double price;
    public EventModel event;
    public long   purchasedAt, usedAt;
}
