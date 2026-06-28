package com.example.ui.compass

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.datastore.SettingsRepository
import com.example.data.sensor.CompassData
import com.example.data.sensor.SensorManagerWrapper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CompassViewModel(
    sensorManagerWrapper: SensorManagerWrapper,
    settingsRepository: SettingsRepository
) : ViewModel() {
    val compassData: StateFlow<CompassData> = sensorManagerWrapper.getCompassDataFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CompassData())

    val trueNorth = settingsRepository.trueNorthFlow.stateIn(viewModelScope, SharingStarted.Lazily, false)
}
