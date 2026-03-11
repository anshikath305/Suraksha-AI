package com.surakshaai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "guardians")
data class Guardian(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phone: String,
    val relation: String,
    val isPrimary: Boolean = true,
    val smsEnabled: Boolean = true,
    val callEnabled: Boolean = true,
    val lastContactedAt: Long? = null
)

