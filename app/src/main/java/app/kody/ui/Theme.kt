package app.kody.ui

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

/** The looks of the box office; [title] is shown in the menu. */
enum class Look(val title: String, val backdrop: Color, val gold: Color, val paper: Color, val ink: Color) {
    EMERALD("Изумрудъ и золото", Color(0xFF0C2F28), Color(0xFFD9B45B), Color(0xFFF5EDDA), Color(0xFF1F2A22)),
    BORDEAUX("Бордо и золото", Color(0xFF4A0F1A), Color(0xFFD9B45B), Color(0xFFF3E9D2), Color(0xFF3A1F14)),
    STAMPED("Гербовая бумага", Color(0xFF1E1A17), Color(0xFFB8975A), Color(0xFFE8D9B5), Color(0xFF3B2A18)),
    STATION("Ночной вокзалъ", Color(0xFF101A30), Color(0xFFF0B24A), Color(0xFFDCE4EE), Color(0xFF15233F)),
    APOTHECARY("Аптекарская бумага", Color(0xFF3A2616), Color(0xFFCDA566), Color(0xFFF1F0E0), Color(0xFF27402E)),
}

/** The chosen look, remembered between launches. */
object Looks {
    var current by mutableStateOf(Look.EMERALD)
        private set

    private fun prefs(context: Context) = context.getSharedPreferences("ui", Context.MODE_PRIVATE)

    fun load(context: Context) {
        val name = prefs(context).getString("look", null)
        current = Look.entries.firstOrNull { it.name == name } ?: Look.EMERALD
    }

    fun choose(context: Context, look: Look) {
        current = look
        prefs(context).edit().putString("look", look.name).apply()
    }
}

val Backdrop get() = Looks.current.backdrop
val Gold get() = Looks.current.gold
val Paper get() = Looks.current.paper
val Ink get() = Looks.current.ink
val Seal = Color(0xFF7A1F1F)
val Approve = Color(0xFF27500A)

@Composable
fun KassaTheme(content: @Composable () -> Unit) {
    val base = Typography()
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            onPrimary = Ink,
            background = Backdrop,
            onBackground = Paper,
            surface = Backdrop,
            onSurface = Paper,
        ),
        typography = base.copy(bodyLarge = base.bodyLarge.copy(fontFamily = Press, fontWeight = FontWeight.Normal)),
        content = content,
    )
}
