package com.surakshaai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "crime_reports")
data class CrimeReport(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val latitude: Double,
    val longitude: Double,
    val severity: Int,
    val category: String,
    val title: String,
    val description: String,
    val reportedAt: Long,
    val source: String
)

