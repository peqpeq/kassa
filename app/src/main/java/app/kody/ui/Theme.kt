package app.kody.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

// Emerald and gold, cream paper: a box office of the Russian Empire.
val Emerald = Color(0xFF0C2F28)
val Gold = Color(0xFFD9B45B)
val Paper = Color(0xFFF5EDDA)
val Ink = Color(0xFF1F2A22)
val Seal = Color(0xFF7A1F1F)

@Composable
fun KassaTheme(content: @Composable () -> Unit) {
    val base = Typography()
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            onPrimary = Ink,
            background = Emerald,
            onBackground = Paper,
            surface = Emerald,
            onSurface = Paper,
        ),
        typography = base.copy(bodyLarge = base.bodyLarge.copy(fontFamily = Press, fontWeight = FontWeight.Normal)),
        content = content,
    )
}
