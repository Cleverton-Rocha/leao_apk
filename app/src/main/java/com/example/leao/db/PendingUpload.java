package com.example.leao.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pending_uploads")
public class PendingUpload {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String type;
    private String payload;
    private long createdAt;

    public PendingUpload() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
