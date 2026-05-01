package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.EventEntity;
import java.util.List;
@Dao
public interface EventDao {
    @Query("SELECT * FROM events ORDER BY eventDate") List<EventEntity> getAll();
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertAll(List<EventEntity> list);
    @Query("DELETE FROM events") void deleteAll();
}