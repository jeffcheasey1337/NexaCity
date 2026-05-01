package com.nexacity.app.db.dao;
import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.nexacity.app.db.entity.MessageEntity;
import java.util.List;
@Dao
public interface MessageDao {
    @Query("SELECT * FROM messages WHERE chatId=:cid ORDER BY createdAt") LiveData<List<MessageEntity>> getByChat(long cid);
    @Query("SELECT * FROM messages WHERE chatId=:cid ORDER BY createdAt") List<MessageEntity> getByChatSync(long cid);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insert(MessageEntity e);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertAll(List<MessageEntity> list);
    @Query("DELETE FROM messages WHERE chatId=:cid") void deleteByChat(long cid);
}