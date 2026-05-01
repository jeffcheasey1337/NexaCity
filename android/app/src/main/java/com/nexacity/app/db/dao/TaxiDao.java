package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.TaxiRideEntity;
import java.util.List;
@Dao
public interface TaxiDao {
    @Query("SELECT * FROM taxi_rides WHERE userId=:uid ORDER BY createdAt DESC") List<TaxiRideEntity> getByUser(long uid);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insert(TaxiRideEntity e);
    @Query("DELETE FROM taxi_rides") void deleteAll();
}