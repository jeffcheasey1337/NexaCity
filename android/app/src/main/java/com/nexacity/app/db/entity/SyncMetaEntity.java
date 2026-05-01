package com.nexacity.app.db.entity;
import androidx.annotation.NonNull;
import androidx.room.*;
@Entity(tableName="sync_meta")
public class SyncMetaEntity {
    @PrimaryKey @NonNull public String key = "";
    public long lastSync;
}