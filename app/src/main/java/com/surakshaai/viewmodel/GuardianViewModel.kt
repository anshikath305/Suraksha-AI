package com.surakshaai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.surakshaai.data.Guardian
import com.surakshaai.data.GuardianDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GuardianViewModel(
    private val guardianDao: GuardianDao
) : ViewModel() {

    val guardians = guardianDao.getAllGuardians()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addGuardian(name: String, phone: String, relation: String) {
        viewModelScope.launch {
            guardianDao.insertGuardian(
                Guardian(
                    name = name,
                    phone = phone,
                    relation = relation,
                    isPrimary = guardians.value.isEmpty()
                )
            )
        }
    }

    fun deleteGuardian(guardian: Guardian) {
        viewModelScope.launch {
            guardianDao.deleteGuardian(guardian)
        }
    }

    fun toggleSms(guardian: Guardian, enabled: Boolean) {
        updateGuardian(guardian.copy(smsEnabled = enabled))
    }

    fun toggleCall(guardian: Guardian, enabled: Boolean) {
        updateGuardian(guardian.copy(callEnabled = enabled))
    }

    fun markPrimary(guardian: Guardian) {
        viewModelScope.launch {
            guardians.value.forEach { existing ->
                if (existing.id == guardian.id) {
                    guardianDao.updateGuardian(existing.copy(isPrimary = true))
                } else if (existing.isPrimary) {
                    guardianDao.updateGuardian(existing.copy(isPrimary = false))
                }
            }
        }
    }

    private fun updateGuardian(guardian: Guardian) {
        viewModelScope.launch {
            guardianDao.updateGuardian(guardian)
        }
    }
}

