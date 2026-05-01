package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CreateOrderRequest {
    public String type, paymentMethod;
    public long   restaurantId;
    public AddressModel address;
    public List<OrderItemRequest> items;
    public String promoCode;
}
