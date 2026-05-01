package com.nexacity.app.db.entity;
import androidx.room.*;
@Entity(tableName="orders")
public class OrderEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long userId, addressId;
    public String status, paymentMethod, paymentStatus, type, notes;
    public double subtotal, deliveryFee, discount, total;
    public long createdAt, updatedAt;
    public static OrderEntity fromModel(com.nexacity.app.model.OrderModel o) {
        OrderEntity e = new OrderEntity();
        e.id = o.id; e.userId = o.userId; e.status = o.status;
        e.total = o.total; e.createdAt = o.createdAt;
        e.updatedAt = (o.updatedAt != null) ? o.updatedAt : 0L;
        return e;
    }
}