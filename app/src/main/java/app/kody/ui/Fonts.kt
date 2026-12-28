package app.kody.ui

import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily

// Android system faces, so nothing has to be bundled.
private fun system(name: String, style: Int = Typeface.NORMAL) =
    FontFamily(androidx.compose.ui.text.font.Typeface(Typeface.create(name, style)))

val Typewriter = system("serif-monospace")
val Poster = system("sans-serif-condensed", Typeface.BOLD)
