package com.surakshaai.services

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class SosController(private val appContext: Context) {

    fun start(userName: String, message: String, stealthMode: Boolean) {
        val intent = Intent(appContext, SosExecutionService::class.java).apply {
            action = SosExecutionService.ACTION_START
            putExtra(SosExecutionService.EXTRA_USER_NAME, userName)
            putExtra(SosExecutionService.EXTRA_CUSTOM_MESSAGE, message)
            putExtra(SosExecutionService.EXTRA_STEALTH, stealthMode)
        }
        ContextCompat.startForegroundService(appContext, intent)
    }

    fun stop() {
        val intent = Intent(appContext, SosExecutionService::class.java).apply {
            action = SosExecutionService.ACTION_STOP
        }
        ContextCompat.startForegroundService(appContext, intent)
    }
}

