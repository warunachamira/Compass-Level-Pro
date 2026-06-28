package com.example.ui.inclinometer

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
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InclinometerScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as CompassLevelApp
    val viewModel: BubbleViewModel = viewModel(factory = provideFactory(app))
    
    val levelData by viewModel.levelData.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inclinometer") },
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
            val angle = if (abs(levelData.pitch) > abs(levelData.roll)) levelData.pitch else levelData.roll
            Text(
                text = "${"%.1f".format(abs(angle))}°",
                fontSize = 72.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Slope Angle",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
