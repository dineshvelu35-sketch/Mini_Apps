package com.rasijyothi.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import com.rasijyothi.app.R
import com.rasijyothi.app.ui.components.DisclaimerCard
import com.rasijyothi.app.ui.components.KolamDivider
import com.rasijyothi.app.ui.components.SectionCard
import com.rasijyothi.app.ui.components.SectionTitle
import com.rasijyothi.app.ui.navigation.TopLevelRoute
import com.rasijyothi.engine.CoverageYears
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Home. In M1 it shows only facts that need no astronomy: today's Gregorian date in the UI
 * language, the coverage window, the privacy promise and the disclaimer. Today's Panchangam
 * summary joins this screen once the M2 engine exists.
 */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()
    val today = remember { LocalDate.now() }
    val todayText = remember(locale, today) {
        today.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
        KolamDivider()

        SectionCard {
            SectionTitle(stringResource(R.string.home_today_label))
            Text(text = todayText, style = MaterialTheme.typography.titleLarge)
        }

        SectionCard {
            SectionTitle(stringResource(R.string.nav_panchangam))
            Text(
                text = stringResource(R.string.milestone_label, TopLevelRoute.PANCHANGAM.milestone.orEmpty()),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                text = stringResource(R.string.home_coverage, CoverageYears.FIRST, CoverageYears.LAST),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        SectionCard {
            Text(text = stringResource(R.string.home_offline_note), style = MaterialTheme.typography.bodyMedium)
        }

        DisclaimerCard()
    }
}
