package com.example.ui.bubble

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.datastore.SettingsRepository
import com.example.data.sensor.LevelData
import com.example.data.sensor.SensorManagerWrapper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class BubbleViewModel(
    sensorManagerWrapper: SensorManagerWrapper,
    settingsRepository: SettingsRepository
) : ViewModel() {
    val levelData: StateFlow<LevelData> = sensorManagerWrapper.getLevelDataFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LevelData())
    
    val sensitivity = settingsRepository.bubbleSensitivityFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, 1f)
        
    val vibrationEnabled = settingsRepository.vibrationEnabledFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, true)
}
