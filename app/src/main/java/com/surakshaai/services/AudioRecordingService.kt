package com.surakshaai.services

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class AudioRecordingState(
    val isRecording: Boolean = false,
    val durationSeconds: Long = 0,
    val filePath: String? = null
)

class AudioRecordingService(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null
    private val _recordingState = MutableStateFlow(AudioRecordingState())
    val recordingState: StateFlow<AudioRecordingState> = _recordingState.asStateFlow()
    private var startTime: Long = 0

    fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun startRecording(): Boolean {
        if (!hasPermission()) return false
        if (_recordingState.value.isRecording) return false

        return try {
            outputFile = File(context.cacheDir, "sos-audio-${System.currentTimeMillis()}.m4a")
            
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outputFile!!.absolutePath)
                prepare()
                start()
            }

            startTime = System.currentTimeMillis()
            _recordingState.value = AudioRecordingState(
                isRecording = true,
                durationSeconds = 0,
                filePath = outputFile?.absolutePath
            )
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun stopRecording(): String? {
        return try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            
            val path = outputFile?.absolutePath
            _recordingState.value = AudioRecordingState(
                isRecording = false,
                durationSeconds = 0,
                filePath = path
            )
            path
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun updateDuration() {
        if (_recordingState.value.isRecording && startTime > 0) {
            val duration = (System.currentTimeMillis() - startTime) / 1000
            _recordingState.value = _recordingState.value.copy(durationSeconds = duration)
        }
    }

    fun getCurrentState(): AudioRecordingState = _recordingState.value
}

