package com.surakshaai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trusted_devices")
data class TrustedDevice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val macAddress: String,
    val autoRelayEnabled: Boolean = true,
    val lastReachableAt: Long? = null
)

