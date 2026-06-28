package com.example.ui.bubble

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.CompassLevelApp
import com.example.ui.provideFactory
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BubbleScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as CompassLevelApp
    val viewModel: BubbleViewModel = viewModel(factory = provideFactory(app))
    
    val levelData by viewModel.levelData.collectAsStateWithLifecycle()
    val sensitivity by viewModel.sensitivity.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bubble Level") },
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Pitch: ${"%.1f".format(levelData.pitch)}°   Roll: ${"%.1f".format(levelData.roll)}°",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            CircularLevel(pitch = levelData.pitch, roll = levelData.roll, sensitivity = sensitivity)
            
            Text("Horizontal (Roll)", style = MaterialTheme.typography.labelLarge)
            LinearLevel(angle = levelData.roll, sensitivity = sensitivity, isVertical = false)
            
            Text("Vertical (Pitch)", style = MaterialTheme.typography.labelLarge)
            LinearLevel(angle = levelData.pitch, sensitivity = sensitivity, isVertical = true)
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun LinearLevel(angle: Float, sensitivity: Float, isVertical: Boolean) {
    val maxAngle = 90f / sensitivity
    val isLevel = abs(angle) < 1f
    
    val bubbleColor by animateColorAsState(
        targetValue = if (isLevel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
        label = "bubbleColor"
    )

    val animatedPos by animateFloatAsState(
        targetValue = (angle / maxAngle).coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "bubblePos"
    )

    val outlineColor = MaterialTheme.colorScheme.outline
    
    Box(
        modifier = Modifier
            .size(if (isVertical) 60.dp else 240.dp, if (isVertical) 240.dp else 60.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(30.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            
            if (isVertical) {
                // Draw target lines
                drawLine(
                    color = outlineColor,
                    start = Offset(0f, center.y - 20f),
                    end = Offset(size.width, center.y - 20f),
                    strokeWidth = 2f
                )
                drawLine(
                    color = outlineColor,
                    start = Offset(0f, center.y + 20f),
                    end = Offset(size.width, center.y + 20f),
                    strokeWidth = 2f
                )
                
                val maxOffset = size.height / 2f - 30f
                drawCircle(
                    color = bubbleColor,
                    radius = 20f,
                    center = Offset(center.x, center.y + animatedPos * maxOffset)
                )
            } else {
                // Draw target lines
                drawLine(
                    color = outlineColor,
                    start = Offset(center.x - 20f, 0f),
                    end = Offset(center.x - 20f, size.height),
                    strokeWidth = 2f
                )
                drawLine(
                    color = outlineColor,
                    start = Offset(center.x + 20f, 0f),
                    end = Offset(center.x + 20f, size.height),
                    strokeWidth = 2f
                )
                
                val maxOffset = size.width / 2f - 30f
                drawCircle(
                    color = bubbleColor,
                    radius = 20f,
                    center = Offset(center.x + animatedPos * maxOffset, center.y)
                )
            }
        }
    }
}

@Composable
fun CircularLevel(pitch: Float, roll: Float, sensitivity: Float) {
    val maxAngle = 90f / sensitivity
    val isLevel = abs(pitch) < 1f && abs(roll) < 1f
    
    val bubbleColor by animateColorAsState(
        targetValue = if (isLevel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
        label = "bubbleColor"
    )

    val animatedX by animateFloatAsState(
        targetValue = (roll / maxAngle).coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "bubbleX"
    )

    val animatedY by animateFloatAsState(
        targetValue = (-pitch / maxAngle).coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "bubbleY"
    )

    Box(
        modifier = Modifier
            .size(300.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val outlineColor = MaterialTheme.colorScheme.outline
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.width / 2f
            
            // Draw crosshairs
            drawLine(
                color = outlineColor,
                start = Offset(0f, center.y),
                end = Offset(size.width, center.y),
                strokeWidth = 2f
            )
            drawLine(
                color = outlineColor,
                start = Offset(center.x, 0f),
                end = Offset(center.x, size.height),
                strokeWidth = 2f
            )

            // Draw target circle
            drawCircle(
                color = outlineColor,
                radius = 30f,
                center = center,
                style = Stroke(width = 4f)
            )
            
            // Draw bubble
            val maxRadius = outerRadius - 40f
            drawCircle(
                color = bubbleColor,
                radius = 30f,
                center = Offset(
                    center.x + animatedX * maxRadius,
                    center.y + animatedY * maxRadius
                )
            )
        }
    }
}
