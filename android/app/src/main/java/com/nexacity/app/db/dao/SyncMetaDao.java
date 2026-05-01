package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.SyncMetaEntity;
@Dao
public interface SyncMetaDao {
    @Query("SELECT lastSync FROM sync_meta WHERE `key`=:key") long getLastSync(String key);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void setLastSync(SyncMetaEntity e);
    default void setLastSync(String key, long ts) {
        SyncMetaEntity e = new SyncMetaEntity(); e.key = key; e.lastSync = ts; setLastSync(e);
    }
}