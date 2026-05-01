package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AdminStats {
    public long   totalUsers, totalOrders, totalProducts;
    public double totalRevenue, revenueToday;
    public int    newUsersToday, ordersToday, pendingDisputes;
    public List<RevenuePoint> revenueChart;
}
