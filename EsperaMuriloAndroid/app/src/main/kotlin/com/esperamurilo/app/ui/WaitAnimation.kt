package com.esperamurilo.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.esperamurilo.app.designsystem.Theme

/**
 * Placeholder for the custom wait animation, mirroring the iOS version.
 *
 * Replace the placeholder block with a real animation (Lottie, custom drawing,
 * etc.). The composable receives `progress` (0 → 1 as the wait elapses),
 * `isRunning` (true while the timer ticks), and `isFinished` (true when zero
 * is reached).
 */
@Composable
fun WaitAnimation(
    progress: Double,
    isRunning: Boolean,
    isFinished: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        Placeholder(isRunning = isRunning, isFinished = isFinished)
    }
}

@Composable
private fun Placeholder(isRunning: Boolean, isFinished: Boolean) {
    val transition = rememberInfiniteTransition(label = "waitPulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "circleScale"
    )

    val iconScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning && !isFinished) 1.08f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "iconPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scale(scale)
            .background(
                color = Theme.Palette.primarySoft.copy(alpha = 0.6f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isFinished) Icons.Filled.Star else Icons.Filled.HourglassBottom,
            contentDescription = null,
            tint = Theme.Palette.primary,
            modifier = Modifier
                .size(72.dp)
                .scale(iconScale)
        )
    }
}
