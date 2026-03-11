package com.surakshaai.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import java.lang.IllegalArgumentException
import com.surakshaai.services.SosController
import com.surakshaai.utils.SettingsRepository

class HomeViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            val appContext = context.applicationContext
            val settingsRepository = SettingsRepository.from(appContext)
            val sosController = SosController(appContext)
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(settingsRepository, sosController) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

