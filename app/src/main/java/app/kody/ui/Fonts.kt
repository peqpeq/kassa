package app.kody.ui

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import app.kody.R

/** Newspaper face for all the text. */
val Press = FontFamily(
    Font(R.font.old_standard, FontWeight.Normal),
    Font(R.font.old_standard_bold, FontWeight.Bold),
)

/** Narrow poster face for the codes. */
@OptIn(ExperimentalTextApi::class)
val Digits = FontFamily(
    Font(
        R.font.oswald,
        FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
)
