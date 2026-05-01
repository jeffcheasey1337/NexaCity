package com.nexacity.app.db.dao;
import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.nexacity.app.db.entity.NotificationEntity;
import java.util.List;
@Dao
public interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC") List<NotificationEntity> getAll();
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC") LiveData<List<NotificationEntity>> getAllLive();
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insert(NotificationEntity e);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertAll(List<NotificationEntity> list);
    @Query("UPDATE notifications SET isRead=1") void markAllRead();
    @Query("UPDATE notifications SET isRead=1 WHERE userId=:uid") void markAllRead(long uid);
    @Query("SELECT COUNT(*) FROM notifications WHERE isRead=0 AND userId=:uid") LiveData<Integer> getUnreadCount(long uid);
    @Query("DELETE FROM notifications") void deleteAll();
}