package com.example.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.datastore.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    val themeMode = repository.themeModeFlow.stateIn(viewModelScope, SharingStarted.Lazily, 0)
    val keepScreenOn = repository.keepScreenOnFlow.stateIn(viewModelScope, SharingStarted.Lazily, false)
    val trueNorth = repository.trueNorthFlow.stateIn(viewModelScope, SharingStarted.Lazily, false)
    val bubbleSensitivity = repository.bubbleSensitivityFlow.stateIn(viewModelScope, SharingStarted.Lazily, 1f)
    val vibrationEnabled = repository.vibrationEnabledFlow.stateIn(viewModelScope, SharingStarted.Lazily, true)
    val soundEnabled = repository.soundEnabledFlow.stateIn(viewModelScope, SharingStarted.Lazily, false)

    fun setThemeMode(mode: Int) = viewModelScope.launch { repository.updateThemeMode(mode) }
    fun setKeepScreenOn(keep: Boolean) = viewModelScope.launch { repository.updateKeepScreenOn(keep) }
    fun setTrueNorth(trueNorth: Boolean) = viewModelScope.launch { repository.updateTrueNorth(trueNorth) }
    fun setBubbleSensitivity(sensitivity: Float) = viewModelScope.launch { repository.updateBubbleSensitivity(sensitivity) }
    fun setVibrationEnabled(enabled: Boolean) = viewModelScope.launch { repository.updateVibrationEnabled(enabled) }
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { repository.updateSoundEnabled(enabled) }
}
