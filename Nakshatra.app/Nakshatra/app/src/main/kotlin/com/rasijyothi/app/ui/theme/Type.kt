package com.rasijyothi.app.ui.theme

import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.rasijyothi.app.R
import com.rasijyothi.app.domain.settings.AppLanguage
import com.rasijyothi.app.domain.settings.Script

/**
 * Bundled Noto Sans fonts (SIL OFL 1.1), one variable TTF per script, fetched by
 * tools/fetch_fonts.py. Weights map to the font's `wght` axis on API 26+.
 * Characters missing from a family (for example Latin digits inside Tamil text) fall back to
 * the system font automatically.
 */
object NakshatraFonts {

    private fun family(@FontRes res: Int): FontFamily = FontFamily(
        Font(res, FontWeight.Normal),
        Font(res, FontWeight.Medium),
        Font(res, FontWeight.SemiBold),
        Font(res, FontWeight.Bold),
    )

    private val latin by lazy { family(R.font.noto_sans) }
    private val tamil by lazy { family(R.font.noto_sans_tamil) }
    private val telugu by lazy { family(R.font.noto_sans_telugu) }
    private val devanagari by lazy { family(R.font.noto_sans_devanagari) }
    private val malayalam by lazy { family(R.font.noto_sans_malayalam) }
    private val kannada by lazy { family(R.font.noto_sans_kannada) }

    fun forScript(script: Script): FontFamily = when (script) {
        Script.LATIN -> latin
        Script.TAMIL -> tamil
        Script.TELUGU -> telugu
        Script.DEVANAGARI -> devanagari
        Script.MALAYALAM -> malayalam
        Script.KANNADA -> kannada
    }
}

/** Material 3 type scale with every style set to the font of the current UI language. */
fun typographyFor(language: AppLanguage): Typography {
    val base = Typography()
    val f = NakshatraFonts.forScript(language.script)
    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = f),
        displayMedium = base.displayMedium.copy(fontFamily = f),
        displaySmall = base.displaySmall.copy(fontFamily = f),
        headlineLarge = base.headlineLarge.copy(fontFamily = f),
        headlineMedium = base.headlineMedium.copy(fontFamily = f),
        headlineSmall = base.headlineSmall.copy(fontFamily = f),
        titleLarge = base.titleLarge.copy(fontFamily = f),
        titleMedium = base.titleMedium.copy(fontFamily = f),
        titleSmall = base.titleSmall.copy(fontFamily = f),
        bodyLarge = base.bodyLarge.copy(fontFamily = f),
        bodyMedium = base.bodyMedium.copy(fontFamily = f),
        bodySmall = base.bodySmall.copy(fontFamily = f),
        labelLarge = base.labelLarge.copy(fontFamily = f),
        labelMedium = base.labelMedium.copy(fontFamily = f),
        labelSmall = base.labelSmall.copy(fontFamily = f),
    )
}
