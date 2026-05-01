package com.nexacity.app.db.entity;
import androidx.room.*;
@Entity(tableName="addresses")
public class AddressEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long userId;
    public String label, fullAddress, city, street, building, apartment;
    public double latitude, longitude, lat, lng;
    public boolean isDefault;
}