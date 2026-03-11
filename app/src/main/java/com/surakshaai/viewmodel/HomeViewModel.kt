package com.surakshaai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.surakshaai.services.SosController
import com.surakshaai.utils.SettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isSosActive: Boolean = false,
    val countdown: Int = 0,
    val stealthModeEnabled: Boolean = false,
    val userName: String = "",
    val customMessage: String = "",
    val statusMessage: String = "Ready",
    val isDimmed: Boolean = false,
    val isCameraActive: Boolean = false,
    val isAudioRecording: Boolean = false,
    val audioRecordingDuration: Long = 0
)

class HomeViewModel(
    private val settingsRepository: SettingsRepository,
    private val sosController: SosController
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.userName,
                settingsRepository.emergencyMessage,
                settingsRepository.stealthMode
            ) { name, message, stealth ->
                Triple(name, message, stealth)
            }.collect { (name, message, stealth) ->
                _uiState.update {
                    it.copy(
                        userName = name,
                        customMessage = message,
                        stealthModeEnabled = stealth,
                        isDimmed = stealth && it.isSosActive
                    )
                }
            }
        }
        
        // Update audio duration when recording
        viewModelScope.launch {
            while (true) {
                delay(1000)
                if (_uiState.value.isAudioRecording) {
                    _uiState.update {
                        it.copy(audioRecordingDuration = it.audioRecordingDuration + 1)
                    }
                }
            }
        }
    }

    fun triggerSos() {
        if (_uiState.value.isSosActive) return

        if (_uiState.value.stealthModeEnabled) {
            startForegroundSos(stealth = true)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSosActive = true, countdown = 3, statusMessage = "Arming SOS") }
            for (i in 3 downTo 1) {
                _uiState.update { it.copy(countdown = i) }
                delay(1000)
            }
            startForegroundSos(stealth = false)
        }
    }

    fun cancelSos() {
        sosController.stop()
        _uiState.value = HomeUiState(
            stealthModeEnabled = _uiState.value.stealthModeEnabled,
            userName = _uiState.value.userName,
            customMessage = _uiState.value.customMessage
        )
    }

    private fun startForegroundSos(stealth: Boolean) {
        _uiState.update {
            it.copy(
                isSosActive = true,
                countdown = 0,
                statusMessage = if (stealth) "Silent SOS live" else "SOS live",
                isDimmed = stealth,
                isCameraActive = true,
                isAudioRecording = true
            )
        }
        sosController.start(
            userName = _uiState.value.userName,
            message = _uiState.value.customMessage,
            stealthMode = stealth
        )
    }
    
    fun updateAudioDuration(duration: Long) {
        _uiState.update {
            it.copy(audioRecordingDuration = duration)
        }
    }
}
