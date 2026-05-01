package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.ReviewEntity;
import java.util.List;
@Dao
public interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE targetId=:tid AND targetType=:type") List<ReviewEntity> getByTarget(long tid, String type);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insert(ReviewEntity e);
    @Query("DELETE FROM reviews") void deleteAll();
}