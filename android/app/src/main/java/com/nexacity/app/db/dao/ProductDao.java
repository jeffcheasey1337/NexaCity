package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.ProductEntity;
import java.util.List;
@Dao
public interface ProductDao {
    @Query("SELECT * FROM products") List<ProductEntity> getAll();
    @Query("SELECT * FROM products WHERE id=:id") ProductEntity getById(long id);
    @Query("SELECT * FROM products WHERE categoryId=:cid") List<ProductEntity> getByCategory(long cid);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insert(ProductEntity e);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertAll(List<ProductEntity> list);
    @Delete void delete(ProductEntity e);
    @Query("DELETE FROM products") void deleteAll();
    @Insert(onConflict=OnConflictStrategy.REPLACE) void upsertFavorites(java.util.List<ProductEntity> list);
}