# Article Position Indicator

When reading an article, the reader top bar displays the article's 1-based position out of the total count (`index / total`, e.g. `3 / 24`) in the list it was opened from.

## Query design

Position and total are computed in a single aggregate SQL query (`articlePosition`) across the three article query files (`articlesByStatus.sq`, `articlesByFeed.sq`, and `articlesBySavedSearch.sq`), covering all five `ArticleFilter` types (`Articles`, `Feeds`, `Folders`, `SavedSearches`, and `Today`):

- `total`: `COUNT(*)` over rows matching the active filter, status, search query, and session cutoff (`since`).
- `before_count`: number of matching rows ordered before the anchor article for the active `SortOrder` (`NEWEST_FIRST` or `OLDEST_FIRST`, breaking ties on `articles.id`).
- `contains_anchor`: verifies the current article is actually a member of the active list. If not (for example, an article opened from a deep link or outside the current filter), `articlePosition` returns `null` and the indicator is hidden.

## Reading session consistency

`ArticleViewModel.load` fetches `account.articlePosition(...)` in the same coroutine and with the exact same `filter`, `sortOrder`, `since = articleCutoff.value`, and `searchQuery` as `account.neighbors(...)`:

- Because `ArticleSessionCutoff` pins articles marked read or unstarred during the reading session (`last_read_at >= since` / `last_unstarred_at >= since`), stepping to next/previous articles advances `index` smoothly while keeping `total` stable.
- `ArticleTopBar` renders the formatted string (`R.string.article_view_position`, `%1$d / %2$d`) in its `title` slot next to the navigation icon, so it hides and shows automatically with the reader chrome.

## Files changed

- `capy/src/main/java/com/jocmp/capy/ArticlePosition.kt`: Added `ArticlePosition(index, total)` data class.
- `capy/src/main/sqldelight/com/jocmp/capy/db/articlesByStatus.sq`, `articlesByFeed.sq`, `articlesBySavedSearch.sq`: Added single-pass `articlePosition` aggregate queries.
- `capy/src/main/java/com/jocmp/capy/persistence/articles/ByArticleStatus.kt`, `ByFeed.kt`, `BySavedSearch.kt`, `ByToday.kt`: Added `position(...)` methods mapping query rows to `ArticlePosition?`.
- `capy/src/main/java/com/jocmp/capy/persistence/ArticleRecords.kt`, `Account.kt`: Exposed `articlePosition(...)` across all `ArticleFilter` variants.
- `capy/src/test/java/com/jocmp/capy/persistence/ArticleRecordsTest.kt`: Added unit tests covering newest-first, oldest-first, feed filters, saved search/tag filters, and out-of-list articles.
- `app/src/main/java/com/capyreader/app/ui/articles/ArticleViewModel.kt`, `ArticleDetailScreen.kt`, `detail/ArticleView.kt`, `detail/ArticleTopBar.kt`, `app/src/main/res/values/strings.xml`: Loaded and displayed `articlePosition` in the reader top bar.
