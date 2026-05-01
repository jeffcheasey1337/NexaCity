package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="users")
public class UserEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String firebaseUid, name, email, phone, avatarUrl, role;
    public boolean isVerified, isBanned;
    public int nexaCoins, level, xpPoints;
    public float rating;
    public long createdAt, updatedAt;
}