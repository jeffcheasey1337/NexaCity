package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ProductRequest {
    public long   categoryId;
    public String title, description;
    public double price, oldPrice;
    public int    stockCount;
    public List<String> imageUrls, tags;
}
