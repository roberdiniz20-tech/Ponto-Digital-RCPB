package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "adjustment_requests")
data class AdjustmentRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeId: String,
    val employeeName: String,
    val requestedDate: String, // e.g. "06/07/2026"
    val requestedTime: String, // e.g. "09:00"
    val type: String, // "Entrada", "Intervalo", "Retorno", "Saída"
    val reason: String,
    val status: String = "Pendente", // "Pendente", "Aprovado", "Rejeitado"
    val timestamp: Long = System.currentTimeMillis()
)
