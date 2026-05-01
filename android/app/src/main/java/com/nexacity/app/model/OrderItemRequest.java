package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OrderItemRequest {
    public long productId;
    public int  quantity;
    public String extras;
}
