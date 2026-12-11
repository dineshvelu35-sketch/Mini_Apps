package com.rasijyothi.app.ui.panchangam

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rasijyothi.app.R
import com.rasijyothi.app.ui.components.ComingSoonScreen
import com.rasijyothi.app.ui.navigation.TopLevelRoute

/** Daily Panchangam. Needs the M2 astronomy engine; no values are shown until it exists. */
@Composable
fun PanchangamScreen(modifier: Modifier = Modifier) {
    ComingSoonScreen(
        titleRes = R.string.nav_panchangam,
        bodyRes = R.string.coming_panchangam_body,
        milestone = TopLevelRoute.PANCHANGAM.milestone.orEmpty(),
        modifier = modifier,
    )
}
