package com.nexacity.app.model;
import java.util.List;
public class OrderModel {
    public long id, userId, addressId, restaurantId;
    public String status, paymentMethod, paymentStatus, type, notes;
    public double subtotal, deliveryFee, discount, total;
    public long createdAt;
    public Long updatedAt;
    public List<OrderItemModel> items;
    public AddressModel address;
    public UserModel courier;
}