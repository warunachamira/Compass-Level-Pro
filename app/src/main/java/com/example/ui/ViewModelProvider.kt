package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.CompassLevelApp
import com.example.ui.compass.CompassViewModel
import com.example.ui.bubble.BubbleViewModel
import com.example.ui.settings.SettingsViewModel
import com.example.ui.sensorinfo.SensorInfoViewModel

fun provideFactory(app: CompassLevelApp): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return when {
            modelClass.isAssignableFrom(CompassViewModel::class.java) -> {
                CompassViewModel(app.container.sensorManagerWrapper, app.container.settingsRepository) as T
            }
            modelClass.isAssignableFrom(BubbleViewModel::class.java) -> {
                BubbleViewModel(app.container.sensorManagerWrapper, app.container.settingsRepository) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(app.container.settingsRepository) as T
            }
            modelClass.isAssignableFrom(SensorInfoViewModel::class.java) -> {
                SensorInfoViewModel(app.container.sensorManagerWrapper) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
