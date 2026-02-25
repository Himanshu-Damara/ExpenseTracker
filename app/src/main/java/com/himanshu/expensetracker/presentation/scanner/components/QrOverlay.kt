package com.himanshu.expensetracker.presentation.scanner.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun QrOverlay(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scanBoxSize = size.minDimension * 0.65f
            val left = (size.width - scanBoxSize) / 2f
            val top = (size.height - scanBoxSize) / 2f

            // Dim overlay
            drawRect(color = Color.Black.copy(alpha = 0.55f))

            // Clear the scan area (transparent cutout)
            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(scanBoxSize, scanBoxSize),
                cornerRadius = CornerRadius(16f, 16f),
                blendMode = BlendMode.Clear
            )

            // Scan box border
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(left, top),
                size = Size(scanBoxSize, scanBoxSize),
                cornerRadius = CornerRadius(16f, 16f),
                style = Stroke(width = 3f)
            )

            // Corner accents (blue)
            val accentColor = Color(0xFF6DD5FA)
            val accentLength = scanBoxSize * 0.12f
            val strokeW = 6f

            // Top-left
            drawLine(accentColor, Offset(left, top + accentLength), Offset(left, top), strokeW)
            drawLine(accentColor, Offset(left, top), Offset(left + accentLength, top), strokeW)
            // Top-right
            drawLine(accentColor, Offset(left + scanBoxSize - accentLength, top), Offset(left + scanBoxSize, top), strokeW)
            drawLine(accentColor, Offset(left + scanBoxSize, top), Offset(left + scanBoxSize, top + accentLength), strokeW)
            // Bottom-left
            drawLine(accentColor, Offset(left, top + scanBoxSize - accentLength), Offset(left, top + scanBoxSize), strokeW)
            drawLine(accentColor, Offset(left, top + scanBoxSize), Offset(left + accentLength, top + scanBoxSize), strokeW)
            // Bottom-right
            drawLine(accentColor, Offset(left + scanBoxSize - accentLength, top + scanBoxSize), Offset(left + scanBoxSize, top + scanBoxSize), strokeW)
            drawLine(accentColor, Offset(left + scanBoxSize, top + scanBoxSize - accentLength), Offset(left + scanBoxSize, top + scanBoxSize), strokeW)
        }

        // Label below viewfinder
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp)
        ) {
            Text(
                text = "Point camera at a UPI QR code",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}
