package com.nexacity.app.db.dao;
import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.nexacity.app.db.entity.CartEntity;
import java.util.List;
@Dao
public interface CartDao {
    @Query("SELECT * FROM cart WHERE userId=:uid") LiveData<List<CartEntity>> getCart(long uid);
    @Query("SELECT * FROM cart WHERE userId=:uid") List<CartEntity> getCartSync(long uid);
    @Query("SELECT * FROM cart WHERE userId=:uid AND productId=:pid LIMIT 1") CartEntity getItem(long uid, long pid);
    @Query("SELECT SUM(price * quantity) FROM cart WHERE userId=:uid") LiveData<Double> getTotal(long uid);
    @Query("SELECT COUNT(*) FROM cart WHERE userId=:uid") LiveData<Integer> getCount(long uid);
    @Query("UPDATE cart SET quantity=:qty WHERE id=:id") void setQty(long id, int qty);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insert(CartEntity e);
    @Delete void delete(CartEntity e);
    @Query("DELETE FROM cart WHERE userId=:uid") void clearCart(long uid);
}