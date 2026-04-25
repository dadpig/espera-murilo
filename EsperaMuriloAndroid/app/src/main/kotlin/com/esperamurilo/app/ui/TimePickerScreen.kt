package com.esperamurilo.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esperamurilo.app.designsystem.Theme
import com.esperamurilo.app.designsystem.cardStyle

private val PRESETS = listOf(5, 15, 30, 60, 180, 600)
private const val MIN_SECONDS = 5f
private const val MAX_SECONDS = 600f

@Composable
fun TimePickerScreen(onStart: (Double) -> Unit) {
    var selectedSeconds by remember { mutableStateOf(30f) }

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
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Header()

            TimeDisplay(seconds = selectedSeconds.toInt())

            PresetGrid(
                selected = selectedSeconds.toInt(),
                onSelect = { selectedSeconds = it.toFloat() }
            )

            FineSlider(
                value = selectedSeconds,
                onValueChange = { selectedSeconds = it }
            )

            Spacer(modifier = Modifier.weight(1f))

            StartButton(onClick = { onStart(selectedSeconds.toDouble()) })
        }
    }
}

@Composable
private fun Header() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Vamos esperar",
            color = Theme.Palette.textPrimary,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Escolha o tempo da espera",
            color = Theme.Palette.textSecondary,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun TimeDisplay(seconds: Int) {
    val animatedSize by animateFloatAsState(targetValue = 64f, label = "displaySize")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardStyle()
            .padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = formatSeconds(seconds),
            color = Theme.Palette.primary,
            fontSize = animatedSize.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = unitLabel(seconds),
            color = Theme.Palette.textSecondary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun PresetGrid(selected: Int, onSelect: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 90.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.height(140.dp)
    ) {
        items(PRESETS) { value ->
            PresetButton(
                label = formatSeconds(value),
                isSelected = selected == value,
                onClick = { onSelect(value) }
            )
        }
    }
}

@Composable
private fun PresetButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(Theme.Layout.buttonCorner)
    val background = if (isSelected) Theme.Palette.primary else Theme.Palette.surface
    val labelColor = if (isSelected) Color.White else Theme.Palette.textPrimary
    val borderModifier = if (isSelected) {
        Modifier
    } else {
        Modifier.border(width = 1.dp, color = Theme.Palette.primarySoft, shape = shape)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isSelected) 6.dp else 3.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (isSelected) 0.08f else 0.03f),
                spotColor = Color.Black.copy(alpha = if (isSelected) 0.08f else 0.03f)
            )
            .background(color = background, shape = shape)
            .then(borderModifier)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = labelColor,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FineSlider(value: Float, onValueChange: (Float) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardStyle()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Ajuste fino",
            color = Theme.Palette.textSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )

        // Step of 5s, range 5..600 → 119 steps (between endpoints).
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = MIN_SECONDS..MAX_SECONDS,
            steps = 118,
            colors = SliderDefaults.colors(
                thumbColor = Theme.Palette.primary,
                activeTrackColor = Theme.Palette.primary,
                inactiveTrackColor = Theme.Palette.primarySoft
            )
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "5s",
                color = Theme.Palette.textSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "10min",
                color = Theme.Palette.textSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun StartButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(Theme.Layout.buttonCorner)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Theme.Palette.primary.copy(alpha = 0.35f),
                spotColor = Theme.Palette.primary.copy(alpha = 0.35f)
            )
            .background(color = Theme.Palette.primary, shape = shape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Começar a espera" }
            .padding(vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.White
            )
            Text(
                text = "Começar",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatSeconds(seconds: Int): String {
    if (seconds < 60) return "${seconds}s"
    val minutes = seconds / 60
    val remainder = seconds % 60
    return if (remainder == 0) "${minutes}min" else "${minutes}m ${remainder}s"
}

private fun unitLabel(seconds: Int): String =
    if (seconds < 60) "segundos" else "minutos"
