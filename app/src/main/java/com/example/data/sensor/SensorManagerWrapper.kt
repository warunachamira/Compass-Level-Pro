package com.example.data.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.atan2
import kotlin.math.sqrt

class SensorManagerWrapper(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    val rotationVectorSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    val accelerometerSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val magnetometerSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    val gravitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)

    fun getAvailableSensors(): List<SensorInfo> {
        return sensorManager.getSensorList(Sensor.TYPE_ALL).map { sensor ->
            SensorInfo(
                name = sensor.name,
                vendor = sensor.vendor,
                version = sensor.version,
                type = sensor.type,
                maxRange = sensor.maximumRange,
                resolution = sensor.resolution,
                power = sensor.power
            )
        }
    }

    fun getCompassDataFlow(): Flow<CompassData> = callbackFlow {
        var accuracy = SensorManager.SENSOR_STATUS_UNRELIABLE
        var lastAccelerometer = FloatArray(3)
        var lastMagnetometer = FloatArray(3)
        var lastAccelerometerSet = false
        var lastMagnetometerSet = false

        val hasRV = rotationVectorSensor != null

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    val rotationMatrix = FloatArray(9)
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    val orientation = FloatArray(3)
                    SensorManager.getOrientation(rotationMatrix, orientation)
                    
                    val azimuthInRadians = orientation[0]
                    val azimuthInDegrees = (Math.toDegrees(azimuthInRadians.toDouble()).toFloat() + 360) % 360
                    
                    trySend(CompassData(azimuthInDegrees, orientation[1], orientation[2], accuracy, true))
                } else if (!hasRV) {
                    if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                        System.arraycopy(event.values, 0, lastAccelerometer, 0, event.values.size)
                        lastAccelerometerSet = true
                    } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                        System.arraycopy(event.values, 0, lastMagnetometer, 0, event.values.size)
                        lastMagnetometerSet = true
                    }

                    if (lastAccelerometerSet && lastMagnetometerSet) {
                        val rotationMatrix = FloatArray(9)
                        val success = SensorManager.getRotationMatrix(rotationMatrix, null, lastAccelerometer, lastMagnetometer)
                        if (success) {
                            val orientation = FloatArray(3)
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val azimuthInRadians = orientation[0]
                            val azimuthInDegrees = (Math.toDegrees(azimuthInRadians.toDouble()).toFloat() + 360) % 360
                            trySend(CompassData(azimuthInDegrees, orientation[1], orientation[2], accuracy, false))
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, newAccuracy: Int) {
                accuracy = newAccuracy
            }
        }

        if (hasRV) {
            sensorManager.registerListener(listener, rotationVectorSensor, SensorManager.SENSOR_DELAY_GAME)
        } else {
            sensorManager.registerListener(listener, accelerometerSensor, SensorManager.SENSOR_DELAY_GAME)
            sensorManager.registerListener(listener, magnetometerSensor, SensorManager.SENSOR_DELAY_GAME)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }

    fun getLevelDataFlow(): Flow<LevelData> = callbackFlow {
        val sensorToUse = gravitySensor ?: accelerometerSensor
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                
                val norm = sqrt((x*x + y*y + z*z).toDouble()).toFloat()
                val nx = x / norm
                val ny = y / norm
                val nz = z / norm

                val pitch = Math.toDegrees(atan2(ny.toDouble(), sqrt((nx*nx + nz*nz).toDouble()))).toFloat()
                val roll = Math.toDegrees(atan2(-nx.toDouble(), nz.toDouble())).toFloat()

                trySend(LevelData(pitch, roll, x, y, z))
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        
        sensorToUse?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME)
        }
        
        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
