package com.rasijyothi.app.ui.jathagam

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rasijyothi.app.R
import com.rasijyothi.app.ui.components.ComingSoonScreen
import com.rasijyothi.app.ui.navigation.TopLevelRoute

/** Birth chart and profiles. Calculations arrive in M3, the screen and PDF export in M5. */
@Composable
fun JathagamScreen(modifier: Modifier = Modifier) {
    ComingSoonScreen(
        titleRes = R.string.nav_jathagam,
        bodyRes = R.string.coming_jathagam_body,
        milestone = TopLevelRoute.JATHAGAM.milestone.orEmpty(),
        modifier = modifier,
    )
}
