package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="taxi_rides")
public class TaxiRideEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long userId, driverId;
    public String status, vehicleClass, fromAddress, toAddress;
    public double fromLat, fromLng, toLat, toLng, price;
    public long createdAt, updatedAt;
}