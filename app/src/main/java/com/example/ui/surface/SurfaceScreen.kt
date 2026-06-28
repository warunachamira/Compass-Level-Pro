package com.example.ui.surface

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.CompassLevelApp
import com.example.ui.bubble.BubbleViewModel
import com.example.ui.provideFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurfaceScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as CompassLevelApp
    val viewModel: BubbleViewModel = viewModel(factory = provideFactory(app))
    
    val levelData by viewModel.levelData.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Surface Level") },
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
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("X: ${"%.2f".format(levelData.x)}", fontSize = 24.sp)
            Text("Y: ${"%.2f".format(levelData.y)}", fontSize = 24.sp)
            Text("Z: ${"%.2f".format(levelData.z)}", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Pitch: ${"%.1f".format(levelData.pitch)}°", fontSize = 32.sp, color = MaterialTheme.colorScheme.primary)
            Text("Roll: ${"%.1f".format(levelData.roll)}°", fontSize = 32.sp, color = MaterialTheme.colorScheme.primary)
        }
    }
}
