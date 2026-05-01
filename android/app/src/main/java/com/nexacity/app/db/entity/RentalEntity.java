package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="rentals")
public class RentalEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String title, description, imageUrl, category, address;
    public double pricePerDay, latitude, longitude;
    public float rating;
    public boolean isAvailable;
}