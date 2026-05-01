package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.RestaurantEntity;
import java.util.List;
@Dao
public interface RestaurantDao {
    @Query("SELECT * FROM restaurants") List<RestaurantEntity> getAll();
    @Query("SELECT * FROM restaurants WHERE id=:id") RestaurantEntity getById(long id);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertAll(List<RestaurantEntity> list);
    @Query("DELETE FROM restaurants") void deleteAll();
}