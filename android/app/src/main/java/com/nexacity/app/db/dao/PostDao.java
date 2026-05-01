package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.PostEntity;
import com.nexacity.app.db.entity.CommentEntity;
import java.util.List;
@Dao
public interface PostDao {
    @Query("SELECT * FROM posts ORDER BY createdAt DESC") List<PostEntity> getAll();
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertAll(List<PostEntity> list);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertComment(CommentEntity e);
    @Query("DELETE FROM posts") void deleteAll();
}