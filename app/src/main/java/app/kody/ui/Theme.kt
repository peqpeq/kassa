package app.kody.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

// Paper tickets on a dark counter.
val Background = Color(0xFF1C1B1F)
val Panel = Color(0xFF2A282F)
val Chalk = Color(0xFFF4EFE6)
val Muted = Color(0xFFA7A1AE)
val Accent = Color(0xFFFFC857)
val OnAccent = Color(0xFF2B1D00)
val Warning = Color(0xFFFF7A66)

@Composable
fun KodyTheme(content: @Composable () -> Unit) {
    val base = Typography()
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            onPrimary = OnAccent,
            background = Background,
            onBackground = Chalk,
            surface = Background,
            onSurface = Chalk,
            onSurfaceVariant = Muted,
            surfaceContainer = Panel,
            surfaceContainerHigh = Panel,
            surfaceContainerHighest = Panel,
            error = Warning,
        ),
        typography = base.copy(
            headlineSmall = base.headlineSmall.copy(fontFamily = Press, fontWeight = FontWeight.Bold),
            titleLarge = base.titleLarge.copy(fontFamily = Press, fontWeight = FontWeight.Bold),
            titleMedium = base.titleMedium.copy(fontFamily = Press, fontWeight = FontWeight.Bold),
            bodyLarge = base.bodyLarge.copy(fontFamily = Press),
            bodyMedium = base.bodyMedium.copy(fontFamily = Press),
            bodySmall = base.bodySmall.copy(fontFamily = Press),
            labelLarge = base.labelLarge.copy(fontFamily = Press, fontWeight = FontWeight.Bold),
        ),
        shapes = Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(14.dp),
            extraLarge = RoundedCornerShape(20.dp),
        ),
        content = content,
    )
}

@Composable
fun Title(size: TextUnit) {
    Text("ТАЛОН", fontFamily = Press, fontWeight = FontWeight.Bold, fontSize = size, letterSpacing = size / 6, color = Chalk)
}
