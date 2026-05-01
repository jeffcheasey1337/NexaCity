package com.nexacity.app.db.dao;
import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.nexacity.app.db.entity.AddressEntity;
import java.util.List;
@Dao
public interface AddressDao {
    @Query("SELECT * FROM addresses WHERE userId=:uid") LiveData<List<AddressEntity>> getByUser(long uid);
    @Query("SELECT * FROM addresses WHERE userId=:uid AND isDefault=1 LIMIT 1") LiveData<AddressEntity> getDefault(long uid);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insert(AddressEntity e);
    @Delete void delete(AddressEntity e);
    @Query("DELETE FROM addresses") void deleteAll();
}