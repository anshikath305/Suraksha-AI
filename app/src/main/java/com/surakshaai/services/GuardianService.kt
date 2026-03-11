package com.surakshaai.services

import com.surakshaai.data.Guardian
import com.surakshaai.data.GuardianDao
import kotlinx.coroutines.flow.first

class GuardianService(private val guardianDao: GuardianDao) {
    suspend fun getGuardians(): List<Guardian> {
        return guardianDao.getAllGuardians().first()
    }
}

