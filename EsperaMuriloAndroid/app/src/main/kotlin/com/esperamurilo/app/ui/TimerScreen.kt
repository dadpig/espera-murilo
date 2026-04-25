package com.esperamurilo.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import com.esperamurilo.app.designsystem.Theme
import com.esperamurilo.app.designsystem.cardStyle
import com.esperamurilo.app.viewmodel.TimerViewModel

@Composable
fun TimerScreen(
    totalSeconds: Double,
    onClose: () -> Unit
) {
    val viewModel: TimerViewModel = viewModel(
        key = "timer-$totalSeconds",
        factory = TimerViewModel.factory(totalSeconds)
    )

    LaunchedEffect(Unit) {
        viewModel.start()
    }

    val state by viewModel.state.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.softGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(
                    horizontal = Theme.Layout.screenPadding,
                    vertical = 16.dp
                ),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            TopBar(
                onClose = {
                    viewModel.pause()
                    onClose()
                }
            )

            Header(isFinished = state.isFinished)

            AnimationStage(
                progress = state.progress,
                isRunning = state.isRunning,
                isFinished = state.isFinished
            )

            CountdownLabel(text = state.formattedRemaining)

            Spacer(modifier = Modifier.weight(1f))

            Controls(
                isRunning = state.isRunning,
                isFinished = state.isFinished,
                onRestart = {
                    viewModel.reset()
                    viewModel.start()
                },
                onPrimary = {
                    when {
                        state.isFinished -> onClose()
                        state.isRunning -> viewModel.pause()
                        else -> viewModel.start()
                    }
                }
            )
        }
    }
}

@Composable
private fun TopBar(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.05f),
                    spotColor = Color.Black.copy(alpha = 0.05f)
                )
                .background(color = Theme.Palette.surface, shape = CircleShape)
                .clickable(onClick = onClose)
                .padding(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Fechar",
                tint = Theme.Palette.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun Header(isFinished: Boolean) {
    Text(
        text = if (isFinished) "Muito bem!" else "Espere um pouquinho",
        color = Theme.Palette.textPrimary,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun AnimationStage(
    progress: Double,
    isRunning: Boolean,
    isFinished: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .cardStyle()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            ProgressRing(
                progress = progress,
                isFinished = isFinished,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
            )

            WaitAnimation(
                progress = progress,
                isRunning = isRunning,
                isFinished = isFinished,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp)
            )
        }
    }
}

@Composable
private fun ProgressRing(
    progress: Double,
    isFinished: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.toFloat().coerceAtLeast(0.001f),
        animationSpec = tween(durationMillis = 100, easing = LinearEasing),
        label = "progress"
    )
    val activeColor = if (isFinished) Theme.Palette.accent else Theme.Palette.primary

    Canvas(modifier = modifier) {
        val strokeWidth = 14.dp.toPx()
        val inset = strokeWidth / 2
        val sideLength = minOf(size.width, size.height) - strokeWidth
        val topLeft = Offset(
            x = (size.width - sideLength) / 2,
            y = (size.height - sideLength) / 2
        )
        val arcSize = Size(sideLength, sideLength)

        drawArc(
            color = Theme.Palette.primarySoft,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )

        drawArc(
            color = activeColor,
            startAngle = -90f,
            sweepAngle = 360f * animatedProgress,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(
                width = strokeWidth,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )
    }
}

@Composable
private fun CountdownLabel(text: String) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Theme.Palette.primary,
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun Controls(
    isRunning: Boolean,
    isFinished: Boolean,
    onRestart: () -> Unit,
    onPrimary: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SecondaryActionButton(
            icon = Icons.Filled.Refresh,
            label = "Reiniciar",
            onClick = onRestart,
            modifier = Modifier.weight(1f)
        )

        val (icon, label) = when {
            isFinished -> Icons.Filled.Check to "Pronto"
            isRunning -> Icons.Filled.Pause to "Pausar"
            else -> Icons.Filled.PlayArrow to "Continuar"
        }

        PrimaryActionButton(
            icon = icon,
            label = label,
            onClick = onPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PrimaryActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(Theme.Layout.buttonCorner)
    Box(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Theme.Palette.primary.copy(alpha = 0.35f),
                spotColor = Theme.Palette.primary.copy(alpha = 0.35f)
            )
            .background(color = Theme.Palette.primary, shape = shape)
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White)
            Text(
                text = label,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SecondaryActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(Theme.Layout.buttonCorner)
    Box(
        modifier = modifier
            .background(color = Theme.Palette.surface, shape = shape)
            .border(
                width = 1.dp,
                color = Theme.Palette.primarySoft,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Theme.Palette.primary)
            Text(
                text = label,
                color = Theme.Palette.primary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
