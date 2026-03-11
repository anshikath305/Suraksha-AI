package com.surakshaai.services

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.surakshaai.data.CrimeReport
import com.surakshaai.data.CrimeReportDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class CrimeDataSeeder(
    private val context: Context,
    private val crimeReportDao: CrimeReportDao
) {
    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        val current = crimeReportDao.streamReports().firstOrNull().orEmpty()
        if (current.isNotEmpty()) return@withContext

        runCatching {
            val json = context.assets.open("mock_crime_reports.json").bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<CrimeReportJson>>() {}.type
            val decoded: List<CrimeReportJson> = Gson().fromJson(json, type)
            crimeReportDao.upsertAll(
                decoded.map {
                    CrimeReport(
                        latitude = it.latitude,
                        longitude = it.longitude,
                        severity = it.severity,
                        category = it.category,
                        title = it.title,
                        description = it.description,
                        reportedAt = it.reportedAt,
                        source = it.source
                    )
                }
            )
        }
    }

    private data class CrimeReportJson(
        val latitude: Double,
        val longitude: Double,
        val severity: Int,
        val category: String,
        val title: String,
        val description: String,
        val reportedAt: Long,
        val source: String
    )
}

