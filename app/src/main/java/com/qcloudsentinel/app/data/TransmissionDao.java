package com.qcloudsentinel.app.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.qcloudsentinel.app.model.TransmissionRecord;

import java.util.List;

@Dao
public interface TransmissionDao {
    @Insert
    long insert(TransmissionRecord record);

    @Update
    void update(TransmissionRecord record);

    @Query("SELECT * FROM transmission_records ORDER BY id ASC")
    LiveData<List<TransmissionRecord>> getAllLiveData();

    @Query("SELECT * FROM transmission_records ORDER BY id ASC")
    List<TransmissionRecord> getAllSync();

    @Query("SELECT * FROM transmission_records WHERE syncStatus = 'QUEUED' ORDER BY priority DESC, timestamp ASC")
    List<TransmissionRecord> getPendingJobs();

    @Query("SELECT * FROM transmission_records ORDER BY id DESC LIMIT 1")
    TransmissionRecord getLastRecordSync();

    @Query("DELETE FROM transmission_records")
    void deleteAll();
}