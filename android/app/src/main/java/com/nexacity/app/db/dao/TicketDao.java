package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.TicketEntity;
import java.util.List;
@Dao
public interface TicketDao {
    @Query("SELECT * FROM tickets WHERE userId=:uid") List<TicketEntity> getByUser(long uid);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insert(TicketEntity e);
    @Query("DELETE FROM tickets") void deleteAll();
}