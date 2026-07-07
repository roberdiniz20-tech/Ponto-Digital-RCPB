package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PontoDao {
    // Time Records
    @Query("SELECT * FROM time_records ORDER BY timestamp DESC")
    fun getAllRecordsFlow(): Flow<List<TimeRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: TimeRecord)

    @Query("DELETE FROM time_records WHERE id = :id")
    suspend fun deleteRecordById(id: Int)

    @Query("DELETE FROM time_records")
    suspend fun clearAllRecords()

    // Adjustment Requests
    @Query("SELECT * FROM adjustment_requests ORDER BY timestamp DESC")
    fun getAllRequestsFlow(): Flow<List<AdjustmentRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: AdjustmentRequest)

    @Update
    suspend fun updateRequest(request: AdjustmentRequest)

    @Query("UPDATE adjustment_requests SET status = :status WHERE id = :id")
    suspend fun updateRequestStatus(id: Int, status: String)

    @Query("DELETE FROM adjustment_requests WHERE id = :id")
    suspend fun deleteRequestById(id: Int)

    @Query("DELETE FROM adjustment_requests")
    suspend fun clearAllRequests()
}
