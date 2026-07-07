package com.example.ui

import android.app.Application
import com.google.firebase.firestore.FirebaseFirestore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdjustmentRequest
import com.example.data.AppDatabase
import com.example.data.PontoRepository
import com.example.data.TimeRecord
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class Employee(val id: String, val name: String, val role: String = "Colaborador")

class PontoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PontoRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PontoRepository(database.pontoDao())
        
        // Populate sample data if DB is empty
        viewModelScope.launch {
            repository.allRecords.collect { records ->
                if (records.isEmpty()) {
                    prepopulateData()
                }
            }
        }
    }

    // Auth & Session States
    private val _currentUser = MutableStateFlow<Employee?>(null)
    val currentUser: StateFlow<Employee?> = _currentUser.asStateFlow()

    private val _isHrMode = MutableStateFlow(false)
    val isHrMode: StateFlow<Boolean> = _isHrMode.asStateFlow()

    // Success event trigger for showing a receipt (Comprovante)
    private val _receiptEvent = MutableSharedFlow<TimeRecord>()
    val receiptEvent: SharedFlow<TimeRecord> = _receiptEvent.asSharedFlow()

    // Lists of records and requests
    val allRecords: StateFlow<List<TimeRecord>> = repository.allRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRequests: StateFlow<List<AdjustmentRequest>> = repository.allRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active records filtered by current employee (when in employee mode)
    val myRecords: StateFlow<List<TimeRecord>> = combine(allRecords, currentUser) { records, user ->
        if (user == null) emptyList()
        else records.filter { it.employeeId == user.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active requests filtered by current employee
    val myRequests: StateFlow<List<AdjustmentRequest>> = combine(allRequests, currentUser) { requests, user ->
        if (user == null) emptyList()
        else requests.filter { it.employeeId == user.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Automatically determine the next logical clock-in type for the current user
    val nextSuggestedType: StateFlow<String> = myRecords.map { records ->
        // Get today's records
        val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val todayRecords = records.filter {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it.timestamp)) == todayStr
        }.sortedBy { it.timestamp }

        when (todayRecords.size) {
            0 -> "Entrada"
            1 -> "Intervalo"
            2 -> "Retorno"
            3 -> "Saída"
            else -> "Entrada Extra" // Standard jornada is complete, allow extra
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Entrada")

    // Actions
    fun login(id: String, name: String, isHr: Boolean = false) {
        if (isHr) {
            _isHrMode.value = true
            _currentUser.value = Employee("HR-999", name, "Gestor de RH")
        } else {
            _isHrMode.value = false
            _currentUser.value = Employee(id, name)
        }
    }

    fun logout() {
        _currentUser.value = null
        _isHrMode.value = false
    }

    fun registerClockIn(location: String, notes: String = "") {
        val user = _currentUser.value ?: return
        val type = nextSuggestedType.value
        val timestamp = System.currentTimeMillis()

        val record = TimeRecord(
            employeeId = user.id,
            employeeName = user.name,
            timestamp = timestamp,
            type = type,
            location = location,
            notes = notes
        )

        viewModelScope.launch {
            repository.insertRecord(record)
            _receiptEvent.emit(record)

            // Sync record to Firestore under "pontos"
            try {
                val db = FirebaseFirestore.getInstance()
                val docData = hashMapOf(
                    "employeeId" to record.employeeId,
                    "employeeName" to record.employeeName,
                    "timestamp" to record.timestamp,
                    "type" to record.type,
                    "location" to record.location,
                    "notes" to record.notes,
                    "criadoEm" to System.currentTimeMillis()
                )
                db.collection("pontos")
                    .document("${record.employeeId}_${record.timestamp}")
                    .set(docData)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun requestAdjustment(date: String, time: String, type: String, reason: String) {
        val user = _currentUser.value ?: return
        val request = AdjustmentRequest(
            employeeId = user.id,
            employeeName = user.name,
            requestedDate = date,
            requestedTime = time,
            type = type,
            reason = reason,
            status = "Pendente"
        )
        viewModelScope.launch {
            repository.insertRequest(request)

            // Sync request to Firestore under "ajustes"
            try {
                val db = FirebaseFirestore.getInstance()
                val docData = hashMapOf(
                    "employeeId" to request.employeeId,
                    "employeeName" to request.employeeName,
                    "requestedDate" to request.requestedDate,
                    "requestedTime" to request.requestedTime,
                    "type" to request.type,
                    "reason" to request.reason,
                    "status" to request.status,
                    "timestamp" to request.timestamp
                )
                db.collection("ajustes")
                    .document("${request.employeeId}_${request.timestamp}")
                    .set(docData)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // HR Actions
    fun approveAdjustment(request: AdjustmentRequest) {
        viewModelScope.launch {
            // Update request status
            repository.updateRequestStatus(request.id, "Aprovado")

            // Parse date and time to generate a real TimeRecord
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateObj = try {
                dateFormat.parse("${request.requestedDate} ${request.requestedTime}")
            } catch (e: Exception) {
                Date(request.timestamp)
            }

            val record = TimeRecord(
                employeeId = request.employeeId,
                employeeName = request.employeeName,
                timestamp = dateObj?.time ?: request.timestamp,
                type = request.type,
                location = "Ajustado via RH",
                notes = "Aprovado pelo gestor. Motivo: ${request.reason}"
            )
            repository.insertRecord(record)

            // Sync approval status to Firestore and upload the generated adjusted record
            try {
                val db = FirebaseFirestore.getInstance()
                // 1. Update the request status on Firestore
                db.collection("ajustes")
                    .document("${request.employeeId}_${request.timestamp}")
                    .update("status", "Aprovado")

                // 2. Add the newly generated adjusted record to "pontos" on Firestore
                val docData = hashMapOf(
                    "employeeId" to record.employeeId,
                    "employeeName" to record.employeeName,
                    "timestamp" to record.timestamp,
                    "type" to record.type,
                    "location" to record.location,
                    "notes" to record.notes,
                    "criadoEm" to System.currentTimeMillis()
                )
                db.collection("pontos")
                    .document("${record.employeeId}_${record.timestamp}")
                    .set(docData)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun rejectAdjustment(request: AdjustmentRequest) {
        viewModelScope.launch {
            repository.updateRequestStatus(request.id, "Rejeitado")

            // Sync rejection status to Firestore
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("ajustes")
                    .document("${request.employeeId}_${request.timestamp}")
                    .update("status", "Rejeitado")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllRecords()
            repository.clearAllRequests()
            prepopulateData()
        }
    }

    private suspend fun prepopulateData() {
        // Pre-populate with some beautiful, convincing history records for demo
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        // Setup for yesterday
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStr = dateFormat.format(calendar.time)

        // Yesterday's records for Carlos Souza
        calendar.set(Calendar.HOUR_OF_DAY, 8)
        calendar.set(Calendar.MINUTE, 2)
        val r1 = TimeRecord(employeeId = "1002", employeeName = "Carlos Souza", timestamp = calendar.timeInMillis, type = "Entrada", location = "Escritório", notes = "Chegada no horário")
        
        calendar.set(Calendar.HOUR_OF_DAY, 12)
        calendar.set(Calendar.MINUTE, 0)
        val r2 = TimeRecord(employeeId = "1002", employeeName = "Carlos Souza", timestamp = calendar.timeInMillis, type = "Intervalo", location = "Escritório", notes = "Almoço")
        
        calendar.set(Calendar.HOUR_OF_DAY, 13)
        calendar.set(Calendar.MINUTE, 5)
        val r3 = TimeRecord(employeeId = "1002", employeeName = "Carlos Souza", timestamp = calendar.timeInMillis, type = "Retorno", location = "Escritório")
        
        calendar.set(Calendar.HOUR_OF_DAY, 17)
        calendar.set(Calendar.MINUTE, 30)
        val r4 = TimeRecord(employeeId = "1002", employeeName = "Carlos Souza", timestamp = calendar.timeInMillis, type = "Saída", location = "Escritório", notes = "Fim da jornada")

        // Yesterday's records for Ana Silva (Home Office)
        calendar.set(Calendar.HOUR_OF_DAY, 9)
        calendar.set(Calendar.MINUTE, 0)
        val r5 = TimeRecord(employeeId = "1001", employeeName = "Ana Silva", timestamp = calendar.timeInMillis, type = "Entrada", location = "Home Office")
        
        calendar.set(Calendar.HOUR_OF_DAY, 18)
        calendar.set(Calendar.MINUTE, 15)
        val r6 = TimeRecord(employeeId = "1001", employeeName = "Ana Silva", timestamp = calendar.timeInMillis, type = "Saída", location = "Home Office")

        repository.insertRecord(r1)
        repository.insertRecord(r2)
        repository.insertRecord(r3)
        repository.insertRecord(r4)
        repository.insertRecord(r5)
        repository.insertRecord(r6)

        // Add a pending request
        val request1 = AdjustmentRequest(
            employeeId = "1001",
            employeeName = "Ana Silva",
            requestedDate = yesterdayStr,
            requestedTime = "13:00",
            type = "Intervalo",
            reason = "Esqueci de marcar a saída para o almoço",
            status = "Pendente",
            timestamp = System.currentTimeMillis() - 4 * 3600 * 1000
        )
        repository.insertRequest(request1)
    }
}
