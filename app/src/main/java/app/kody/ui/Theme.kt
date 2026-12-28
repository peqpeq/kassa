package app.kody.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import app.kody.R

// Same visual language as longarm: tinted near-black, outlined cards, one accent.
val Background = Color(0xFF0E1312)
val CardColor = Color(0xFF161D1B)
val Ink = Color(0xFFE8F2EE)
val Muted = Color(0xFF8A9A94)
val Accent = Color(0xFF2FD197)
val OnAccent = Color(0xFF05231A)
val AccentSoft = Color(0xFF14362B)
val Warning = Color(0xFFFF7A66)
val Outline = Color(0x24E8F2EE)
val CardBorder = BorderStroke(1.5.dp, Outline)

@OptIn(ExperimentalTextApi::class)
private fun family(resource: Int) = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.Bold).map {
        Font(resource, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
    },
)

private val Body = family(R.font.onest)
val Display = family(R.font.space_grotesk)

private fun typography(): Typography {
    val base = Typography()
    fun TextStyle.body() = copy(fontFamily = Body)
    return base.copy(
        headlineSmall = base.headlineSmall.copy(fontFamily = Display, fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontFamily = Display, fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.body(),
        bodyLarge = base.bodyLarge.body(),
        bodyMedium = base.bodyMedium.body(),
        bodySmall = base.bodySmall.body(),
        labelLarge = base.labelLarge.body(),
    )
}

@Composable
fun KodyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            onPrimary = OnAccent,
            primaryContainer = AccentSoft,
            onPrimaryContainer = Ink,
            background = Background,
            onBackground = Ink,
            surface = Background,
            onSurface = Ink,
            onSurfaceVariant = Muted,
            surfaceContainer = CardColor,
            surfaceContainerHigh = CardColor,
            surfaceContainerHighest = CardColor,
            outline = Outline,
            error = Warning,
        ),
        typography = typography(),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(12.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(24.dp),
        ),
        content = content,
    )
}

/** Two-tone name, like the longarm wordmark. */
@Composable
fun Wordmark(size: TextUnit) {
    Row {
        Text("ko", fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = size, color = Ink)
        Text("dy", fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = size, color = Accent)
    }
}
