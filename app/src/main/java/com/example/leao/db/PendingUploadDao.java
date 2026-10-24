package com.example.leao.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PendingUploadDao {

    @Insert
    long insert(PendingUpload upload);

    @Query("SELECT * FROM pending_uploads ORDER BY createdAt ASC LIMIT :limit")
    List<PendingUpload> nextBatch(int limit);

    @Delete
    void delete(PendingUpload upload);

    @Query("SELECT COUNT(*) FROM pending_uploads")
    int count();

    @Query("DELETE FROM pending_uploads WHERE createdAt < :cutoff")
    void deleteOlderThan(long cutoff);
}
