package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OrderItemModel {
    public long   id, productId;
    public String productTitle, productImageUrl;
    public double unitPrice;
    public int    quantity;
    public double itemTotal;
}
