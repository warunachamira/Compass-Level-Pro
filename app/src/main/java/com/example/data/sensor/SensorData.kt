package com.example.data.sensor

data class CompassData(
    val azimuth: Float = 0f,
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val accuracy: Int = 0,
    val hasRotationVector: Boolean = false
)

data class LevelData(
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
)

data class SensorInfo(
    val name: String,
    val vendor: String,
    val version: Int,
    val type: Int,
    val maxRange: Float,
    val resolution: Float,
    val power: Float
)
