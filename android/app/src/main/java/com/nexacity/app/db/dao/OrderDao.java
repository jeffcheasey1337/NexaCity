package com.nexacity.app.db.dao;
import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.nexacity.app.db.entity.OrderEntity;
import com.nexacity.app.db.entity.OrderItemEntity;
import java.util.List;
@Dao
public interface OrderDao {
    @Query("SELECT * FROM orders WHERE userId=:uid ORDER BY createdAt DESC") List<OrderEntity> getByUser(long uid);
    @Query("SELECT * FROM orders WHERE id=:id") OrderEntity getById(long id);
    @Query("SELECT * FROM orders WHERE id=:serverId") OrderEntity getByServerId(long serverId);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insert(OrderEntity e);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertItems(List<OrderItemEntity> items);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void upsertAll(List<OrderEntity> list);
    @Query("DELETE FROM orders") void deleteAll();
    @Query("SELECT COUNT(*) FROM orders WHERE status='PENDING'") LiveData<Integer> getPending();
}