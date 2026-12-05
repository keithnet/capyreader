package com.capyreader.app.ui.articles

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.PaneExpansionState
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.capyreader.app.preferences.AppPreferences
import com.capyreader.app.ui.isArticleSinglePane
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * Bridges the list-detail [PaneExpansionState] (owned by the Scene at the [App] level) down into the
 * reader entry, so the reader's top-bar toggle can expand/collapse the detail pane. `null` when no
 * expandable pane is present (compact / single-pane).
 */
val LocalArticlePaneExpansion = compositionLocalOf<ArticlePaneExpansion?> { null }

private val DetailFullscreenAnchor = PaneExpansionAnchor.Proportion(0f)
private val ListFullscreenAnchor = PaneExpansionAnchor.Proportion(1f)

const val DefaultPaneExpansionIndex = 1

val PinnedFeedListCompactWidth = 280.dp
val PinnedFeedListExpandedWidth = 300.dp

private fun articlePaneAnchors(
    directive: PaneScaffoldDirective,
    pinnedFeedListWidth: Dp = 0.dp,
): List<PaneExpansionAnchor> = buildList {
    add(PaneExpansionAnchor.Proportion(0f))
    add(
        PaneExpansionAnchor.Offset.fromStart(
            directive.defaultPanePreferredWidth + pinnedFeedListWidth + directive.horizontalPartitionSpacerSize / 2
        )
    )
    (30..70 step 5).forEach { add(PaneExpansionAnchor.Proportion(it / 100f)) }
    add(PaneExpansionAnchor.Proportion(1f))
}

@Stable
class ArticlePaneExpansion(
    val state: PaneExpansionState,
    val isFullscreen: Boolean,
    val isDetailHidden: Boolean,
    private val anchors: List<PaneExpansionAnchor>,
    private val lastAnchorIndex: Int,
    private val scope: CoroutineScope,
) {
    private val isListFullscreen get() = lastAnchorIndex == anchors.lastIndex

    fun toggleFullscreen() {
        scope.launch {
            if (isFullscreen) {
                state.animateTo(anchors[lastAnchorIndex])
            } else {
                state.animateTo(DetailFullscreenAnchor)
            }
        }
    }

    suspend fun restore() {
        if (isListFullscreen) {
            state.animateTo(DetailFullscreenAnchor)
        } else {
            state.animateTo(anchors[lastAnchorIndex])
        }
    }

    fun reset() {
        scope.launch {
            if (isFullscreen) {
                state.animateTo(anchors[lastAnchorIndex])
            }
        }
    }

    fun expandForPinnedFeedList() {
        scope.launch {
            state.animateTo(anchors[DefaultPaneExpansionIndex])
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun rememberArticlePaneExpansion(
    directive: PaneScaffoldDirective,
    pinnedFeedListWidth: Dp = 0.dp,
    appPreferences: AppPreferences = koinInject(),
): ArticlePaneExpansion {
    val anchors = remember(directive, pinnedFeedListWidth) {
        articlePaneAnchors(directive, pinnedFeedListWidth)
    }

    val savedIndex = appPreferences.paneExpansionAnchor.get()
        .coerceIn(0, anchors.lastIndex)

    val paneExpansionState = rememberPaneExpansionState(
        anchors = anchors,
        initialAnchoredIndex = savedIndex,
    )
    val compact = isArticleSinglePane()
    val scope = rememberCoroutineScope()
    var lastAnchorIndex by rememberSaveable { mutableIntStateOf(savedIndex) }
    val listFullscreenIndex = anchors.lastIndex

    LaunchedEffect(paneExpansionState.currentAnchor) {
        val anchor = paneExpansionState.currentAnchor ?: return@LaunchedEffect
        val index = anchors.indexOf(anchor)

        if (index in 1..listFullscreenIndex) {
            lastAnchorIndex = index
            appPreferences.paneExpansionAnchor.set(index)
        }
    }

    val isFullscreen = !compact &&
            paneExpansionState.currentAnchor == DetailFullscreenAnchor

    val isDetailHidden = !compact &&
            paneExpansionState.currentAnchor == ListFullscreenAnchor

    var previousPinnedWidth by remember { mutableStateOf(pinnedFeedListWidth) }
    LaunchedEffect(pinnedFeedListWidth, compact) {
        if (pinnedFeedListWidth == previousPinnedWidth) {
            return@LaunchedEffect
        }
        previousPinnedWidth = pinnedFeedListWidth

        if (!compact && !isFullscreen && !isDetailHidden) {
            val targetIndex = if (pinnedFeedListWidth > 0.dp) {
                DefaultPaneExpansionIndex
            } else {
                lastAnchorIndex.coerceIn(1, listFullscreenIndex)
            }
            paneExpansionState.animateTo(anchors[targetIndex])
        }
    }

    return remember(paneExpansionState, isFullscreen, isDetailHidden, lastAnchorIndex, anchors, scope) {
        ArticlePaneExpansion(
            state = paneExpansionState,
            isFullscreen = isFullscreen,
            isDetailHidden = isDetailHidden,
            anchors = anchors,
            lastAnchorIndex = lastAnchorIndex,
            scope = scope,
        )
    }
}

@Composable
fun WindowInsets.listPaneInsets(isFeedListPinned: Boolean = false): WindowInsets {
    val paneExpansion = LocalArticlePaneExpansion.current
    val hasEndEdge = isArticleSinglePane() || paneExpansion == null || paneExpansion.isDetailHidden
    val hasStartEdge = !isFeedListPinned

    return when {
        hasStartEdge && hasEndEdge -> this
        hasStartEdge -> only(WindowInsetsSides.Start + WindowInsetsSides.Vertical)
        hasEndEdge -> only(WindowInsetsSides.End + WindowInsetsSides.Vertical)
        else -> only(WindowInsetsSides.Vertical)
    }
}
