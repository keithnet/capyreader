package com.capyreader.app.ui.settings.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.capyreader.app.R
import com.capyreader.app.common.RowItem
import com.capyreader.app.preferences.AppPreferences
import com.capyreader.app.preferences.ThemeMode
import com.capyreader.app.ui.collectChangesWithCurrent
import com.capyreader.app.ui.components.FormSection
import com.capyreader.app.ui.components.LabelStyle
import com.capyreader.app.ui.components.TextSwitch
import com.capyreader.app.ui.components.ThemePicker
import org.koin.androidx.compose.koinViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ThemeModeRow(viewModel: DisplaySettingsViewModel = koinViewModel()) {
    val options = ThemeMode.entries

    RowItem {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            options.forEachIndexed { index, mode ->
                ToggleButton(
                    checked = viewModel.themeMode == mode,
                    onCheckedChange = { viewModel.updateThemeMode(mode) },
                    modifier = Modifier.weight(1f),
                    shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    }
                ) {
                    Text(stringResource(mode.translationKey))
                }
            }
        }
    }
}

@Composable
fun ThemeRow(viewModel: DisplaySettingsViewModel = koinViewModel()) {
    ThemePicker(appPreferences = viewModel.appPreferences)
}

@Composable
fun PureBlackRow(viewModel: DisplaySettingsViewModel = koinViewModel()) {
    RowItem {
        TextSwitch(
            onCheckedChange = viewModel::updatePureBlackDarkMode,
            checked = viewModel.pureBlackDarkMode,
            title = stringResource(R.string.settings_pure_black_dark_mode)
        )
    }
}

@Composable
fun AccentColorsRow(viewModel: DisplaySettingsViewModel = koinViewModel()) {
    val appTheme by viewModel.appPreferences.appTheme.collectChangesWithCurrent()

    if (!appTheme.supportsFeedAccentColor) {
        return
    }

    RowItem {
        TextSwitch(
            onCheckedChange = viewModel::updateAccentColors,
            checked = viewModel.accentColors,
            title = stringResource(R.string.settings_accent_colors)
        )
    }
}

@Composable
fun SinglePaneArticlesRow(viewModel: DisplaySettingsViewModel = koinViewModel()) {
    val singlePaneArticles by viewModel.singlePaneArticles.collectChangesWithCurrent()

    RowItem {
        TextSwitch(
            onCheckedChange = viewModel::updateSinglePaneArticles,
            checked = singlePaneArticles,
            title = stringResource(R.string.settings_single_pane_articles_title),
            subtitle = stringResource(R.string.settings_single_pane_articles_subtitle),
        )
    }
}

@Composable
fun SinglePaneSettingsRow(viewModel: DisplaySettingsViewModel = koinViewModel()) {
    val singlePaneSettings by viewModel.singlePaneSettings.collectChangesWithCurrent()

    RowItem {
        TextSwitch(
            onCheckedChange = viewModel::updateSinglePaneSettings,
            checked = singlePaneSettings,
            title = stringResource(R.string.settings_single_pane_settings_title),
            subtitle = stringResource(R.string.settings_single_pane_settings_subtitle),
        )
    }
}

@Composable
fun OpenExternalLinksAdjacentRow(viewModel: DisplaySettingsViewModel = koinViewModel()) {
    val openExternalLinksAdjacent by viewModel.openExternalLinksAdjacent.collectChangesWithCurrent()

    RowItem {
        TextSwitch(
            onCheckedChange = viewModel::updateOpenExternalLinksAdjacent,
            checked = openExternalLinksAdjacent,
            title = stringResource(R.string.settings_open_external_links_adjacent_title),
            subtitle = stringResource(R.string.settings_open_external_links_adjacent_subtitle),
        )
    }
}

@Composable
fun FullWidthMediaCaptionsRow(viewModel: DisplaySettingsViewModel = koinViewModel()) {
    val fullWidthMediaCaptions by viewModel.fullWidthMediaCaptions.collectChangesWithCurrent()

    RowItem {
        TextSwitch(
            onCheckedChange = viewModel::updateFullWidthMediaCaptions,
            checked = fullWidthMediaCaptions,
            title = stringResource(R.string.settings_full_width_media_captions_title),
            subtitle = stringResource(R.string.settings_full_width_media_captions_subtitle),
        )
    }
}

@Composable
fun PinFeedListRow(viewModel: DisplaySettingsViewModel = koinViewModel()) {
    val pinFeedList by viewModel.pinFeedList.collectChangesWithCurrent()

    RowItem {
        TextSwitch(
            onCheckedChange = viewModel::updatePinFeedList,
            checked = pinFeedList,
            title = stringResource(R.string.settings_pin_feed_list_title),
            subtitle = stringResource(R.string.settings_pin_feed_list_subtitle),
        )
    }
}

@Composable
fun ArticleWidthRow(viewModel: DisplaySettingsViewModel = koinViewModel()) {
    val options = AppPreferences.ArticleWidthOptions
    val articleWidthPercent by viewModel.articleWidthPercent.collectChangesWithCurrent()
    val selectedIndex = options.indexOf(articleWidthPercent).takeIf { it >= 0 } ?: 0
    var sliderPosition by remember(selectedIndex) {
        mutableFloatStateOf(selectedIndex.toFloat())
    }

    FormSection(
        title = stringResource(R.string.settings_article_width_title),
        labelStyle = LabelStyle.COMPACT,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Slider(
                steps = options.size - 2,
                modifier = Modifier.weight(1f),
                valueRange = 0f..(options.size - 1).toFloat(),
                value = sliderPosition,
                onValueChange = {
                    sliderPosition = it
                    options.getOrNull(it.roundToInt())?.let { percent ->
                        viewModel.updateArticleWidthPercent(percent)
                    }
                },
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .widthIn(min = 48.dp)
            ) {
                Text(
                    text = if (articleWidthPercent == AppPreferences.ARTICLE_WIDTH_AUTO) {
                        stringResource(R.string.settings_article_width_auto)
                    } else {
                        "$articleWidthPercent%"
                    },
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
