package com.example.ui.sensorinfo

import androidx.lifecycle.ViewModel
import com.example.data.sensor.SensorInfo
import com.example.data.sensor.SensorManagerWrapper

class SensorInfoViewModel(
    sensorManagerWrapper: SensorManagerWrapper
) : ViewModel() {
    val sensors: List<SensorInfo> = sensorManagerWrapper.getAvailableSensors()
}
