# Tablet Layout

Display & Appearance > Layout adds six settings for customizing tablet layouts independently.

| Setting                         | Preference                     | Default | Effect                                                                         |
|---------------------------------|--------------------------------|---------|--------------------------------------------------------------------------------|
| Single-pane articles            | `single_pane_articles`         | `false` | Opens articles full screen instead of side-by-side with the article list       |
| Pin feed list                   | `pin_feed_list`                | `false` | Keeps the feed list visible beside the article list on wide screens (>= 600dp) |
| Article width                   | `article_width_percent`        | `0`     | Sets reader content width to `Auto` (640dp max) or `50%`–`100%`                |
| Single-pane settings            | `single_pane_settings`         | `false` | Shows settings categories and panels on separate screens                       |
| Open external links side-by-side | `open_external_links_adjacent` | `true`  | Launches external browser in Android split-screen on tablets                   |
| Full-width media captions       | `full_width_media_captions`    | `false` | Left-aligns image captions across the full width instead of centering          |

All defaults preserve the existing adaptive behavior until changed. The Add Account screen remains governed by the standard window size class.

## Single-pane articles

When `single_pane_articles` is enabled, `App` provides `LocalSinglePaneArticles = true` and builds the main `ListDetailSceneStrategy` directive via `calculateAppPaneScaffoldDirective(forceSinglePane = true)` (`maxHorizontalPartitions = 1`, `horizontalPartitionSpacerSize = 0.dp`).

All article list/reader helpers read `isArticleSinglePane()` (`LocalSinglePaneArticles.current || isSinglePane()`):

- Tapping an article opens it full screen with the shared-axis-X transition and removes the draggable split-pane handle.
- `ArticleNavigationIcon` shows a Close (`X`) button instead of the fullscreen expand/collapse button.
- `ArticleDetailScreen` omits the right-pane `CapyPlaceholder` while loading, and `ArticleListEmptyView` shows the empty-list illustration.
- `ScrollToSelectedArticleEffect` skips scrolling the background list when stepping next/previous in the reader.

## Pin feed list

When `pin_feed_list` is enabled and the physical window is at least `WIDTH_DP_MEDIUM_LOWER_BOUND` (`600dp`, checked via `canPinFeedList()`), `ArticleScreen` pins the feed list inline beside the article list whenever the list pane has at least `560dp` of width:

- **Combined with Single-pane articles:** Browsing displays `[Feed List | Article List]` side by side (`280dp` sidebar under `720dp`, `300dp` at `720dp` and wider). Opening an article transitions smoothly to a full-screen reader; navigating back returns to `[Feed List | Article List]`.
- **With standard two-pane tablet layout:** `rememberArticlePaneExpansion` offsets the default list-pane expansion anchor by `PinnedFeedListCompactWidth` (`280dp`) so `[Feed List | Article List | Article Detail]` has room by default. Dragging the pane divider narrower than `560dp` falls back to the modal drawer rather than crushing the article list, and expanding the reader to fullscreen hides both the feed list and article list.
- **Quick toggle:** On screens where `canPinFeedList()` is `true`, `FeedList` displays a Pin/Unpin button in its header so users can pin or unpin directly from the drawer without opening Settings.
- **Drawer, insets, and back navigation:**
  - While pinned, `ArticleScreen` clears `LocalAppDrawer` content (closing the modal drawer if open), hides the hamburger button in `ArticleListTopBar`, and avoids modal drawer open/close calls.
  - `WindowInsets.listPaneInsets(isFeedListPinned)` omits the start inset on the article list scaffold, top bar, and search overlay while `PermanentDrawerSheet` owns the start edge.
  - `ArticleListBackHandler` ignores `BackAction.OPEN_DRAWER` and drawer-close interception when the feed list is pinned.

## Article width

Display & Appearance > Layout includes an **Article width** slider with stops for `Auto` (`0`, default) and `50%` through `100%` in `5%` increments:

- When set to `Auto`, `ArticleReaderContent` keeps the default `640dp` `MAX_READER_WIDTH` cap.
- When set to a percentage (`50%`–`100%`), `ArticleReaderContent` centers the article column at `fillMaxWidth(percent / 100f)` with standard `16dp` horizontal padding.

## Single-pane settings, external links, and media captions

- **Single-pane settings:** `App` provides `LocalSinglePaneSettings`. `SettingsView`, `SettingsList`, and `SettingsPanelScaffold` read `isSettingsSinglePane()` and pass `forceSinglePane = LocalSinglePaneSettings.current` into `calculateAppPaneScaffoldDirective()`, switching Settings between two-pane and single-pane navigation independently of the article list.
- **Open external links side-by-side:** `provideLinkOpener` computes `openExternalAdjacent = openExternalLinksAdjacent && !isSinglePane()`, letting tablet users disable Android's adjacent split-screen browser launch while keeping it enabled by default.
- **Full-width media captions:** `App` provides `LocalFullWidthMediaCaptions`. `CaptionOverlay` in `ArticleMediaView` left-aligns captions across `fillMaxWidth()` when `LocalFullWidthMediaCaptions.current || isSinglePane()`.

## Article list read toggle button

Article List > Layout adds an optional **Read toggle button** (`article_display_show_read_toggle`, default `false`):

- Adds a vertically centered `48dp` `IconButton` with a `16dp` dot icon (`Icons.Rounded.FiberManualRecord` when unread, `Icons.Outlined.FiberManualRecord` when read) along the right edge of every article row (`ArticleListItem.endAction`).
- Tapping it toggles read/unread via `LocalArticleActions` without opening the article, and updates live in the Article List settings preview card.

## Files changed

- `app/src/main/java/com/capyreader/app/preferences/AppPreferences.kt`: Added `singlePaneArticles`, `singlePaneSettings`, `openExternalLinksAdjacent`, `fullWidthMediaCaptions`, `pinFeedList`, `articleListOptions.showReadToggle`, and `readerOptions.articleWidthPercent` preferences plus `ArticleWidthOptions`.
- `app/src/main/java/com/capyreader/app/ui/LayoutHelpers.kt`: Added `LocalSinglePaneArticles`, `LocalSinglePaneSettings`, `LocalFullWidthMediaCaptions`, `isArticleSinglePane()`, `isSettingsSinglePane()`, `canPinFeedList()`, and `calculateAppPaneScaffoldDirective()`.
- `app/src/main/java/com/capyreader/app/ui/App.kt`: Provided the layout composition locals, wired `calculateAppPaneScaffoldDirective(forceSinglePane = singlePaneArticles)`, and passed `pinnedFeedListWidth` to `rememberArticlePaneExpansion()`.
- `app/src/main/java/com/capyreader/app/ui/LocalLinkOpener.kt`: Gated `openExternalAdjacent` on `openExternalLinksAdjacent`.
- `app/src/main/java/com/capyreader/app/ui/articles/ArticlePaneExpansion.kt`: Used `isArticleSinglePane()`, added pinned feed list anchor offset, automatic re-anchoring on pin toggle, `expandForPinnedFeedList()`, and `isFeedListPinned` handling in `listPaneInsets()`.
- `app/src/main/java/com/capyreader/app/ui/articles/ArticleScreen.kt`: Used `isArticleSinglePane()`, rendered inline `PermanentDrawerSheet` + `VerticalDivider` when pinned, guarded modal drawer calls, and wired the pin toggle callback.
- `app/src/main/java/com/capyreader/app/ui/articles/ArticleDetailScreen.kt`, `ArticleList.kt`, `ArticleListEmptyView.kt`, `LayoutNavigationEffect.kt`, `detail/ArticleNavigationIcon.kt`: Switched to `isArticleSinglePane()`, and wired `showReadToggle` into `ArticleRowOptions` in `ArticleList.kt`.
- `app/src/main/java/com/capyreader/app/ui/articles/ArticleRow.kt`, `list/ArticleListItem.kt`, `settings/panels/ArticleListSettings.kt`: Added `ArticleReadToggleButton`, the `endAction` slot on `ArticleListItem`, `ShowReadToggleRow`, and live preview support.
- `app/src/main/java/com/capyreader/app/ui/articles/detail/ArticleReader.kt`, `reader/ArticleReaderContent.kt`: Wired `articleWidthPercent` to size the reader column at `fillMaxWidth(percent / 100f)` or `MAX_READER_WIDTH` (`640dp`) when `Auto`.
- `app/src/main/java/com/capyreader/app/ui/articles/feeds/FeedList.kt`: Added optional Pin/Unpin button in the header row.
- `app/src/main/java/com/capyreader/app/ui/articles/list/ArticleListTopBar.kt`, `SearchView.kt`: Added `showDrawerButton` and `isFeedListPinned` support.
- `app/src/main/java/com/capyreader/app/ui/articles/ArticleListBackHandler.kt`: Added `isDrawerPinned` guard for back-navigation drawer handling.
- `app/src/main/java/com/capyreader/app/ui/articles/media/ArticleMediaView.kt`: Applied `LocalFullWidthMediaCaptions` in `CaptionOverlay`.
- `app/src/main/java/com/capyreader/app/ui/settings/SettingsView.kt`, `SettingsList.kt`, `SettingsPanelScaffold.kt`: Wired `LocalSinglePaneSettings` and `isSettingsSinglePane()`.
- `app/src/main/java/com/capyreader/app/ui/settings/panels/DisplaySettingsViewModel.kt`, `DisplaySettingsRows.kt`: Added preference bindings and UI rows for all six layout controls.
- `app/src/main/java/com/capyreader/app/ui/settings/registry/Setting.kt`, `SettingsRegistry.kt`, `SettingContent.kt`: Registered all six settings under Display & Appearance > Layout with search keywords.
- `app/src/main/res/values/strings.xml`: Added titles, subtitles, and pin/unpin content description strings.
- `app/src/test/java/com/capyreader/app/preferences/AppPreferencesTest.kt`, `app/src/test/java/com/capyreader/app/ui/settings/registry/SettingsRegistryTest.kt`: Added tests for defaults, persistence, and settings search.
