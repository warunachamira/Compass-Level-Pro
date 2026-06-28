package com.example.ui.compass

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.CompassLevelApp
import com.example.ui.provideFactory
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompassScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as CompassLevelApp
    val viewModel: CompassViewModel = viewModel(factory = provideFactory(app))
    
    val compassData by viewModel.compassData.collectAsStateWithLifecycle()
    val trueNorth by viewModel.trueNorth.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Compass") },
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
            val azimuth = compassData.azimuth
            val direction = getDirectionString(azimuth)

            Text(
                text = "${azimuth.toInt()}°",
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = direction,
                fontSize = 32.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(48.dp))

            CompassDial(azimuth)
        }
    }
}

fun getDirectionString(azimuth: Float): String {
    val directions = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    val index = (((azimuth + 22.5f) % 360) / 45).toInt()
    return directions[index]
}

@Composable
fun CompassDial(azimuth: Float) {
    val currentRotation = -azimuth

    Box(
        modifier = Modifier
            .size(300.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val outlineColor = MaterialTheme.colorScheme.outline
        val primaryColor = MaterialTheme.colorScheme.primary
        
        Canvas(modifier = Modifier
            .fillMaxSize()
            .rotate(currentRotation)) {
            val radius = size.width / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Draw ticks
            for (i in 0 until 360 step 15) {
                val angle = Math.toRadians(i.toDouble() - 90)
                val startRadius = if (i % 90 == 0) radius - 40f else radius - 20f
                val start = Offset(
                    (center.x + startRadius * cos(angle)).toFloat(),
                    (center.y + startRadius * sin(angle)).toFloat()
                )
                val end = Offset(
                    (center.x + radius * cos(angle)).toFloat(),
                    (center.y + radius * sin(angle)).toFloat()
                )
                drawLine(
                    color = outlineColor,
                    start = start,
                    end = end,
                    strokeWidth = if (i % 90 == 0) 8f else 4f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Draw static needle
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            
            val pathNorth = Path().apply {
                moveTo(center.x, center.y - 120f)
                lineTo(center.x - 20f, center.y)
                lineTo(center.x + 20f, center.y)
                close()
            }
            
            drawPath(pathNorth, Color.Red)
            
            val pathSouth = Path().apply {
                moveTo(center.x, center.y + 120f)
                lineTo(center.x - 20f, center.y)
                lineTo(center.x + 20f, center.y)
                close()
            }
            
            drawPath(pathSouth, outlineColor.copy(alpha = 0.5f))
        }

        // Draw labels
        Box(modifier = Modifier.fillMaxSize().rotate(currentRotation)) {
            val labels = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
            labels.forEachIndexed { index, label ->
                val angle = index * 45f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(angle)
                        .padding(24.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (index % 2 == 0) 24.sp else 16.sp,
                        color = if (label == "N") Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
