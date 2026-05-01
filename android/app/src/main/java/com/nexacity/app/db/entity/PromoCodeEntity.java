package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="promo_codes")
public class PromoCodeEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String code, discountType, applicableTo;
    public double discountValue, minOrderAmount;
    public int usageLimit, usageCount;
    public boolean isActive;
    public long expiresAt;
}