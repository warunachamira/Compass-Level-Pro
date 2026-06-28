package com.example.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.CompassLevelApp
import com.example.ui.provideFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as CompassLevelApp
    val viewModel: SettingsViewModel = viewModel(factory = provideFactory(app))
    
    val keepScreenOn by viewModel.keepScreenOn.collectAsStateWithLifecycle()
    val trueNorth by viewModel.trueNorth.collectAsStateWithLifecycle()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val sensitivity by viewModel.bubbleSensitivity.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingSwitch("Keep Screen On", keepScreenOn) { viewModel.setKeepScreenOn(it) }
            SettingSwitch("Use True North (if available)", trueNorth) { viewModel.setTrueNorth(it) }
            SettingSwitch("Enable Vibration", vibrationEnabled) { viewModel.setVibrationEnabled(it) }
            SettingSwitch("Enable Sound", soundEnabled) { viewModel.setSoundEnabled(it) }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("Theme", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                FilterChip(selected = themeMode == 0, onClick = { viewModel.setThemeMode(0) }, label = { Text("System") })
                FilterChip(selected = themeMode == 1, onClick = { viewModel.setThemeMode(1) }, label = { Text("Light") })
                FilterChip(selected = themeMode == 2, onClick = { viewModel.setThemeMode(2) }, label = { Text("Dark") })
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Bubble Sensitivity")
            Slider(
                value = sensitivity,
                onValueChange = { viewModel.setBubbleSensitivity(it) },
                valueRange = 0.5f..2f
            )
        }
    }
}

@Composable
fun SettingSwitch(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
