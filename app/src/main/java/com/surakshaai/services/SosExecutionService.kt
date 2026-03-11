package com.surakshaai.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import com.surakshaai.MainActivity
import com.surakshaai.R
import com.surakshaai.data.DatabaseModule
import com.surakshaai.data.Guardian
import com.surakshaai.data.SosEvent
import com.surakshaai.utils.NetworkCondition
import com.surakshaai.utils.NetworkMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SosExecutionService : LifecycleService() {

    companion object {
        const val ACTION_START = "com.surakshaai.action.START_SOS"
        const val ACTION_STOP = "com.surakshaai.action.STOP_SOS"
        const val EXTRA_CUSTOM_MESSAGE = "extra_custom_message"
        const val EXTRA_USER_NAME = "extra_user_name"
        const val EXTRA_STEALTH = "extra_stealth"
        private const val NOTIFICATION_CHANNEL_ID = "sos_channel"
        private const val NOTIFICATION_ID = 4101
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var database: com.surakshaai.data.PanicSafeDatabase
    private lateinit var guardianService: GuardianService
    private lateinit var locationService: LocationService
    private lateinit var bluetoothRelayManager: BluetoothRelayManager
    private lateinit var audioRecordingService: com.surakshaai.services.AudioRecordingService
    private lateinit var networkMonitor: NetworkMonitor

    private var isRecording = false
    private var currentAudioPath: String? = null
    private var lastLocation: Location? = null

    override fun onCreate() {
        super.onCreate()
        database = DatabaseModule.provideDatabase(applicationContext)
        guardianService = GuardianService(database.guardianDao())
        locationService = LocationService(applicationContext)
        bluetoothRelayManager = BluetoothRelayManager(applicationContext, database.trustedDeviceDao())
        networkMonitor = NetworkMonitor(applicationContext)
        audioRecordingService = com.surakshaai.services.AudioRecordingService(applicationContext)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return try {
            when (intent?.action) {
                ACTION_START -> {
                    if (!isRecording) {
                        val customMessage = intent.getStringExtra(EXTRA_CUSTOM_MESSAGE).orEmpty()
                        val userName = intent.getStringExtra(EXTRA_USER_NAME).orEmpty()
                        val stealth = intent.getBooleanExtra(EXTRA_STEALTH, false)
                        try {
                            startForeground(NOTIFICATION_ID, buildNotification("SOS engaged", stealth))
                        } catch (e: Exception) {
                            // If foreground service fails, continue anyway
                            e.printStackTrace()
                        }
                        startPipeline(userName, customMessage, stealth)
                    }
                }
                ACTION_STOP -> {
                    stopPipeline()
                }
            }
            START_STICKY
        } catch (e: Exception) {
            // Never crash the service
            e.printStackTrace()
            START_STICKY
        }
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    private fun startPipeline(userName: String, customMessage: String, stealth: Boolean) {
        isRecording = true
        serviceScope.launch {
            try {
                // Start separate audio recording - don't crash if it fails
                try {
                    if (audioRecordingService.hasPermission()) {
                        audioRecordingService.startRecording()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Continue even if audio recording fails
                }
                
                triggerHaptics(stealth)
                
                // Get location - don't crash if it fails
                try {
                    lastLocation = locationService.getCurrentLocation()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                
                val location = lastLocation
                val guardians = try {
                    guardianService.getGuardians()
                } catch (e: Exception) {
                    e.printStackTrace()
                    emptyList()
                }
                
                val message = composeMessage(userName, customMessage, location)
                
                // Dispatch alerts - don't crash if it fails
                try {
                    dispatchAlerts(message, guardians)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                
                // Save event - don't crash if it fails
                try {
                    database.sosEventDao().insert(
                        SosEvent(
                            latitude = location?.latitude,
                            longitude = location?.longitude,
                            status = "ACTIVE",
                            message = message,
                            deliveredVia = networkMonitor.currentCondition().toString(),
                            videoPath = null,
                            severity = "HIGH"
                        )
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            } catch (e: Exception) {
                // Never crash - log and continue
                e.printStackTrace()
            }
        }
    }

    private fun stopPipeline() {
        serviceScope.launch {
            runCatching { currentAudioPath = audioRecordingService.stopRecording() }
            database.sosEventDao().insert(
                SosEvent(
                    latitude = lastLocation?.latitude,
                    longitude = lastLocation?.longitude,
                    status = "COMPLETED",
                    message = "SOS session completed",
                    deliveredVia = "STOPPED",
                    videoPath = null,
                    severity = "HIGH"
                )
            )
            isRecording = false
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private suspend fun dispatchAlerts(message: String, guardians: List<Guardian>) {
        if (guardians.isEmpty()) return

        when (networkMonitor.currentCondition()) {
            NetworkCondition.Online -> {
                sendSmsToGuardians(message, guardians.filter { it.smsEnabled })
                autoDialGuardians(guardians.filter { it.callEnabled })
            }
            NetworkCondition.LowBandwidth -> {
                sendSmsToGuardians(message, guardians.filter { it.smsEnabled })
            }
            NetworkCondition.Offline -> {
                val delivered = bluetoothRelayManager.relayMessage(message)
                if (!delivered) {
                    sendSmsToGuardians(message, guardians.filter { it.smsEnabled })
                }
            }
        }
    }

    private fun sendSmsToGuardians(message: String, guardians: List<Guardian>) {
        val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            this.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
        guardians.forEach { guardian ->
            runCatching {
                smsManager.sendTextMessage(guardian.phone, null, message, null, null)
            }
        }
    }

    private fun autoDialGuardians(guardians: List<Guardian>) {
        guardians.forEach { guardian ->
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:${guardian.phone}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching {
                startActivity(intent)
                Thread.sleep(1500)
            }
        }
    }

    private fun composeMessage(userName: String, custom: String, location: Location?): String {
        val mapLink = location?.let { "https://maps.google.com/?q=${it.latitude},${it.longitude}" }
        return buildString {
            append("SOS from ${userName.ifBlank { "SurakshaAI User" }}. ")
            append(custom.ifBlank { "I need immediate help." })
            mapLink?.let {
                append("\nLocation: ").append(it)
            }
        }
    }

    private fun triggerHaptics(stealth: Boolean) {
        if (stealth) return
        val vibrator = ContextCompat.getSystemService(applicationContext, Vibrator::class.java)
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 200, 300), -1))
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(500)
            }
        }
    }

    private fun buildNotification(content: String, stealth: Boolean): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, SosExecutionService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle(if (stealth) "Silent SOS running" else "SOS recording active")
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .addAction(R.drawable.ic_launcher_foreground, "Stop SOS", stopIntent)
            .setColor(Color.RED)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "SurakshaAI SOS",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = "Foreground channel for SOS recording"
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}

