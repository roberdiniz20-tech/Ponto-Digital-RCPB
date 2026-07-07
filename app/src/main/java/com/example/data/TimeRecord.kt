package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "time_records")
data class TimeRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeId: String,
    val employeeName: String,
    val timestamp: Long,
    val type: String, // "Entrada" (Entry), "Intervalo" (Break Start), "Retorno" (Break End), "Saída" (Exit)
    val location: String, // e.g. "Home Office", "Escritório", "Externa"
    val notes: String = ""
)
