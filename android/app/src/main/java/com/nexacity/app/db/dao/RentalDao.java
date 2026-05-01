package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.RentalEntity;
import java.util.List;
@Dao
public interface RentalDao {
    @Query("SELECT * FROM rentals") List<RentalEntity> getAll();
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertAll(List<RentalEntity> list);
    @Query("DELETE FROM rentals") void deleteAll();
}