package com.capyreader.app.ui

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND

val LocalSinglePaneArticles = compositionLocalOf { false }

val LocalSinglePaneSettings = compositionLocalOf { false }

val LocalFullWidthMediaCaptions = compositionLocalOf { false }

@Composable
fun currentWindowSizeClass() = currentWindowAdaptiveInfo().windowSizeClass

@Composable
fun isExpanded(): Boolean {
    return currentWindowSizeClass().isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)
}

@Composable
fun isLarge(): Boolean {
    return currentWindowSizeClass().isWidthAtLeastBreakpoint(1000)
}

@Composable
fun isSinglePane(): Boolean {
    return currentWindowSizeClass().minWidthDp < WIDTH_DP_EXPANDED_LOWER_BOUND
}

@Composable
fun isArticleSinglePane(): Boolean {
    return LocalSinglePaneArticles.current || isSinglePane()
}

@Composable
fun isSettingsSinglePane(): Boolean {
    return LocalSinglePaneSettings.current || isSinglePane()
}

@Composable
fun canPinFeedList(): Boolean {
    return currentWindowSizeClass().isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)
}

@Composable
fun isAtLeastMediumHeight(): Boolean {
    return currentWindowSizeClass().isHeightAtLeastBreakpoint(HEIGHT_DP_MEDIUM_LOWER_BOUND)
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun calculateAppPaneScaffoldDirective(
    forceSinglePane: Boolean = false,
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfoV2(),
): PaneScaffoldDirective {
    return remember(windowAdaptiveInfo, forceSinglePane) {
        val directive = calculatePaneScaffoldDirective(windowAdaptiveInfo)
        if (forceSinglePane) {
            directive.copy(
                maxHorizontalPartitions = 1,
                horizontalPartitionSpacerSize = 0.dp,
            )
        } else {
            directive
        }
    }
}
