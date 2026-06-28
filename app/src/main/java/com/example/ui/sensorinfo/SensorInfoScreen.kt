package com.example.ui.sensorinfo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.CompassLevelApp
import com.example.data.sensor.SensorInfo
import com.example.ui.provideFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorInfoScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as CompassLevelApp
    val viewModel: SensorInfoViewModel = viewModel(factory = provideFactory(app))
    
    val sensors = viewModel.sensors

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sensor Information") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sensors) { sensor ->
                SensorItem(sensor)
            }
        }
    }
}

@Composable
fun SensorItem(sensor: SensorInfo) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = sensor.name, style = MaterialTheme.typography.titleMedium)
            Text(text = "Vendor: ${sensor.vendor}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Version: ${sensor.version}", style = MaterialTheme.typography.bodySmall)
            Text(text = "Max Range: ${sensor.maxRange}", style = MaterialTheme.typography.bodySmall)
            Text(text = "Resolution: ${sensor.resolution}", style = MaterialTheme.typography.bodySmall)
            Text(text = "Power: ${sensor.power} mA", style = MaterialTheme.typography.bodySmall)
        }
    }
}
