package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="categories")
public class CategoryEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String name, icon, color;
    public int sortOrder;
    public boolean isActive;
}