package com.surakshaai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.surakshaai.data.TrustedDevice
import com.surakshaai.data.TrustedDeviceDao
import com.surakshaai.utils.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

data class SettingsUiState(
    val userName: String = "",
    val emergencyMessage: String = "",
    val stealthMode: Boolean = false,
    val trustedDevices: List<TrustedDevice> = emptyList()
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val trustedDeviceDao: TrustedDeviceDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.userName,
                settingsRepository.emergencyMessage,
                settingsRepository.stealthMode,
                trustedDeviceDao.streamDevices()
            ) { name, message, stealth, devices ->
                SettingsUiState(
                    userName = name,
                    emergencyMessage = message,
                    stealthMode = stealth,
                    trustedDevices = devices
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch { settingsRepository.updateUserName(name) }
    }

    fun updateMessage(message: String) {
        viewModelScope.launch { settingsRepository.updateEmergencyMessage(message) }
    }

    fun toggleStealth(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.updateStealthMode(enabled) }
    }

    fun upsertTrustedDevice(name: String, mac: String) {
        viewModelScope.launch {
            trustedDeviceDao.upsert(
                TrustedDevice(
                    name = name,
                    macAddress = mac,
                    autoRelayEnabled = true
                )
            )
        }
    }
}

