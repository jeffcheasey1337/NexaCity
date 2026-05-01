package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.FavoriteEntity;
@Dao
public interface FavoriteDao {
    @Insert(onConflict=OnConflictStrategy.REPLACE) void add(FavoriteEntity e);
    @Query("DELETE FROM favorites WHERE userId=:uid AND targetType=:type AND targetId=:id") void remove(long uid, String type, long id);
    @Query("SELECT COUNT(*)>0 FROM favorites WHERE userId=:uid AND targetType=:type AND targetId=:id") boolean isFavorite(long uid, String type, long id);
}