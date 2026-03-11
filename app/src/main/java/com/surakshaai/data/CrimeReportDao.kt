package com.surakshaai.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CrimeReportDao {
    @Query("SELECT * FROM crime_reports")
    fun streamReports(): Flow<List<CrimeReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(reports: List<CrimeReport>)

    @Query("DELETE FROM crime_reports")
    suspend fun clear()
}

