package com.nexacity.app.db.dao;
import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.nexacity.app.db.entity.UserEntity;
import java.util.List;
@Dao
public interface UserDao {
    @Query("SELECT * FROM users") List<UserEntity> getAll();
    @Query("SELECT * FROM users WHERE id=:id") UserEntity getById(long id);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insert(UserEntity e);
    @Delete void delete(UserEntity e);
    @Query("DELETE FROM users") void deleteAll();
    @Query("UPDATE users SET isBanned=:banned WHERE id=:id") void setBanned(long id, boolean banned);
    @Query("SELECT COUNT(*) FROM users") LiveData<Integer> getTotal();
}