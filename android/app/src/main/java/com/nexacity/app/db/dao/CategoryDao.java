package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.CategoryEntity;
import java.util.List;
@Dao
public interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder") List<CategoryEntity> getAll();
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertAll(List<CategoryEntity> list);
    @Query("DELETE FROM categories") void deleteAll();
}