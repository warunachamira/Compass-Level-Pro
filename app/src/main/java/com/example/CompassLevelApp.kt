package com.example

import android.app.Application
import com.example.data.datastore.SettingsRepository
import com.example.data.sensor.SensorManagerWrapper

class CompassLevelApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainerImpl(this)
    }
}

interface AppContainer {
    val sensorManagerWrapper: SensorManagerWrapper
    val settingsRepository: SettingsRepository
}

class AppContainerImpl(private val applicationContext: Application) : AppContainer {
    override val sensorManagerWrapper: SensorManagerWrapper by lazy {
        SensorManagerWrapper(applicationContext)
    }
    override val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(applicationContext)
    }
}
