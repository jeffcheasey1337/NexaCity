package com.nexacity.app.db.entity;
import androidx.room.*;
@Entity(tableName="search_history")
public class SearchHistoryEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long userId; public String query; public long createdAt;
}