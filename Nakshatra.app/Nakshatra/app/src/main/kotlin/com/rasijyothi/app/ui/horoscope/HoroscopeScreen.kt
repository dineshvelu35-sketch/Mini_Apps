package com.rasijyothi.app.ui.horoscope

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rasijyothi.app.R
import com.rasijyothi.app.ui.components.ComingSoonScreen
import com.rasijyothi.app.ui.navigation.TopLevelRoute

/** Rasi Palan (Gocharam-based predictions). Delivered by the M4 rules engine. */
@Composable
fun HoroscopeScreen(modifier: Modifier = Modifier) {
    ComingSoonScreen(
        titleRes = R.string.nav_horoscope,
        bodyRes = R.string.coming_horoscope_body,
        milestone = TopLevelRoute.HOROSCOPE.milestone.orEmpty(),
        modifier = modifier,
    )
}
