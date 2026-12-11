package com.rasijyothi.app.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.rasijyothi.app.R

@StringRes
fun TopLevelRoute.labelRes(): Int = when (this) {
    TopLevelRoute.HOME -> R.string.nav_home
    TopLevelRoute.HOROSCOPE -> R.string.nav_horoscope
    TopLevelRoute.PANCHANGAM -> R.string.nav_panchangam
    TopLevelRoute.JATHAGAM -> R.string.nav_jathagam
    TopLevelRoute.MORE -> R.string.nav_more
}

@DrawableRes
fun TopLevelRoute.iconRes(): Int = when (this) {
    TopLevelRoute.HOME -> R.drawable.ic_nav_home
    TopLevelRoute.HOROSCOPE -> R.drawable.ic_nav_horoscope
    TopLevelRoute.PANCHANGAM -> R.drawable.ic_nav_panchangam
    TopLevelRoute.JATHAGAM -> R.drawable.ic_nav_jathagam
    TopLevelRoute.MORE -> R.drawable.ic_nav_more
}
