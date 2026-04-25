package com.esperamurilo.app.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object Theme {
    object Palette {
        val background = Color(red = 0.96f, green = 0.97f, blue = 1.00f)
        val surface = Color.White
        val primary = Color(red = 0.45f, green = 0.63f, blue = 0.95f)
        val primarySoft = Color(red = 0.80f, green = 0.87f, blue = 0.99f)
        val accent = Color(red = 0.58f, green = 0.82f, blue = 0.70f)
        val textPrimary = Color(red = 0.18f, green = 0.22f, blue = 0.32f)
        val textSecondary = Color(red = 0.47f, green = 0.52f, blue = 0.62f)
    }

    object Layout {
        val cardCorner = 24.dp
        val buttonCorner = 18.dp
        val screenPadding = 24.dp
    }

    val softGradient: Brush = Brush.verticalGradient(
        colors = listOf(
            Color(red = 0.93f, green = 0.95f, blue = 1.00f),
            Color(red = 0.98f, green = 0.96f, blue = 1.00f)
        )
    )
}

fun Modifier.cardStyle(): Modifier = this
    .shadow(
        elevation = 12.dp,
        shape = RoundedCornerShape(Theme.Layout.cardCorner),
        ambientColor = Color.Black.copy(alpha = 0.05f),
        spotColor = Color.Black.copy(alpha = 0.05f)
    )
    .background(
        color = Theme.Palette.surface,
        shape = RoundedCornerShape(Theme.Layout.cardCorner)
    )

private val EsperaColorScheme = lightColorScheme(
    primary = Theme.Palette.primary,
    onPrimary = Color.White,
    background = Theme.Palette.background,
    onBackground = Theme.Palette.textPrimary,
    surface = Theme.Palette.surface,
    onSurface = Theme.Palette.textPrimary,
    secondary = Theme.Palette.accent
)

@Composable
fun EsperaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsperaColorScheme,
        typography = Typography(),
        content = content
    )
}
