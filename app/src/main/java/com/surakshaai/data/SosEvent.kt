package com.surakshaai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sos_events")
data class SosEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val triggeredAt: Long = System.currentTimeMillis(),
    val latitude: Double?,
    val longitude: Double?,
    val status: String,
    val message: String,
    val videoPath: String?,
    val deliveredVia: String,
    val severity: String
)

