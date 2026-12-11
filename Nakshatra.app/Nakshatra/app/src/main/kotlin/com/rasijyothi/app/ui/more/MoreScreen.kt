package com.rasijyothi.app.ui.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rasijyothi.app.BuildConfig
import com.rasijyothi.app.R
import com.rasijyothi.app.data.settings.LanguageController
import com.rasijyothi.app.domain.settings.ThemeMode
import com.rasijyothi.app.ui.components.DisclaimerCard
import com.rasijyothi.app.ui.components.SectionCard
import com.rasijyothi.app.ui.components.SectionTitle
import com.rasijyothi.app.ui.theme.NakshatraFonts
import com.rasijyothi.app.ui.theme.currentAppLanguage

/** Settings (language, theme), upcoming tools, About and the disclaimer. */
@Composable
fun MoreScreen(
    modifier: Modifier = Modifier,
    viewModel: MoreViewModel = viewModel(factory = MoreViewModel.Factory),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val language = currentAppLanguage()
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )

        SectionCard {
            SectionTitle(stringResource(R.string.settings_language))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { showLanguageDialog = true }
                    .padding(vertical = 8.dp),
            ) {
                Text(
                    text = language.nativeName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = NakshatraFonts.forScript(language.script),
                )
            }
        }

        SectionCard {
            SectionTitle(stringResource(R.string.settings_theme))
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    RadioRow(
                        label = stringResource(mode.labelRes()),
                        selected = settings.themeMode == mode,
                        onClick = { viewModel.setThemeMode(mode) },
                    )
                }
            }
        }

        SectionCard {
            SectionTitle(stringResource(R.string.more_tools_title))
            Text(stringResource(R.string.more_tools_body), style = MaterialTheme.typography.bodyMedium)
        }

        SectionCard {
            SectionTitle(stringResource(R.string.about_title))
            Text(
                stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(stringResource(R.string.about_privacy), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.about_fonts), style = MaterialTheme.typography.bodySmall)
        }

        DisclaimerCard()
    }

    if (showLanguageDialog) {
        LanguageDialog(
            current = language,
            onSelect = { selected ->
                showLanguageDialog = false
                if (selected != language) LanguageController.apply(selected)
            },
            onDismiss = { showLanguageDialog = false },
        )
    }
}

@Composable
internal fun RadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelContent: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        if (labelContent != null) {
            labelContent()
        } else {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
