package com.surakshaai.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import java.lang.IllegalArgumentException
import com.surakshaai.data.DatabaseModule
import com.surakshaai.utils.SettingsRepository

class SettingsViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            val appContext = context.applicationContext
            val database = DatabaseModule.provideDatabase(appContext)
            val repo = SettingsRepository.from(appContext)
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repo, database.trustedDeviceDao()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

