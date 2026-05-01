package com.nexacity.app.db.entity;
import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName="favorites", primaryKeys={"userId","targetType","targetId"})
public class FavoriteEntity {
    public long userId, targetId;
    @NonNull public String targetType = "";
    public long addedAt;
}