package com.maitra.maitragpt.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maitra.maitragpt.ui.theme.*

// Animated neon border
fun Modifier.neonBorder(
    color: Color = NeonBlue,
    width: Dp = 1.dp,
    cornerRadius: Dp = 16.dp
): Modifier = this.border(width, color.copy(alpha = 0.6f), RoundedCornerShape(cornerRadius))

// Glow background behind element
fun Modifier.glowEffect(color: Color = NeonBlue, radius: Float = 80f): Modifier = this.drawBehind {
    drawCircle(brush = Brush.radialGradient(listOf(color.copy(0.25f), Color.Transparent), radius = radius))
}

// Horizontal gradient brush helper
fun neonGradient(alpha: Float = 1f): Brush = Brush.linearGradient(
    listOf(NeonBlue.copy(alpha), NeonPurple.copy(alpha))
)

// Vertical subtle card gradient
fun cardGradient(): Brush = Brush.verticalGradient(
    listOf(CardSurface, DarkCard)
)

// Scanlines overlay
fun DrawScope.drawScanlines() {
    var y = 0f
    while (y < size.height) {
        drawLine(ScanLine, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1f)
        y += 4f
    }
}

// Cyber grid
fun DrawScope.drawCyberGrid(color: Color = Color(0xFF0A1428), spacing: Float = 48f) {
    var x = 0f
    while (x < size.width) { drawLine(color, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, size.height), 0.5f); x += spacing }
    var y = 0f
    while (y < size.height) { drawLine(color, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 0.5f); y += spacing }
}
