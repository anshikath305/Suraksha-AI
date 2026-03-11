package com.surakshaai.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SosEventDao {
    @Query("SELECT * FROM sos_events ORDER BY triggeredAt DESC")
    fun streamEvents(): Flow<List<SosEvent>>

    @Insert
    suspend fun insert(event: SosEvent): Long
}

