package com.example.data

import kotlinx.coroutines.flow.Flow

class PontoRepository(private val pontoDao: PontoDao) {

    // Time Records
    val allRecords: Flow<List<TimeRecord>> = pontoDao.getAllRecordsFlow()

    suspend fun insertRecord(record: TimeRecord) {
        pontoDao.insertRecord(record)
    }

    suspend fun deleteRecordById(id: Int) {
        pontoDao.deleteRecordById(id)
    }

    suspend fun clearAllRecords() {
        pontoDao.clearAllRecords()
    }

    // Adjustment Requests
    val allRequests: Flow<List<AdjustmentRequest>> = pontoDao.getAllRequestsFlow()

    suspend fun insertRequest(request: AdjustmentRequest) {
        pontoDao.insertRequest(request)
    }

    suspend fun updateRequest(request: AdjustmentRequest) {
        pontoDao.updateRequest(request)
    }

    suspend fun updateRequestStatus(id: Int, status: String) {
        pontoDao.updateRequestStatus(id, status)
    }

    suspend fun deleteRequestById(id: Int) {
        pontoDao.deleteRequestById(id)
    }

    suspend fun clearAllRequests() {
        pontoDao.clearAllRequests()
    }
}
