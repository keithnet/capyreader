# Miniflux Tags

Miniflux exposes per-entry tags on `Entry.tags` (`List<String>`) across its entry endpoints (`GET /v1/entries`, `GET /v1/entries/{entryID}`, etc.) and accepts repeated `tags` query parameters for filtering. Capy retrieves, stores, and filters Miniflux tags using the existing `saved_searches` and `saved_search_articles` tables.

## Storage model

Miniflux has no separate `/v1/tags` endpoint and does not support editing tags on existing entries via its REST API. Tags exist only as string lists on entries and are matched case-insensitively by Miniflux.

- Each tag is trimmed, blank entries are dropped, and duplicates are collapsed case-insensitively.
- `saved_searches.id` stores the lowercase tag (`tag.lowercase()`) and `saved_searches.name` preserves the first-seen display casing via `INSERT OR IGNORE` (`upsertIfMissing`), preventing casing flip-flops across entries and preserving `show_unread_badge`.
- `saved_searches.upsert` was also updated from `INSERT OR REPLACE` to `ON CONFLICT(id) DO UPDATE` so `show_unread_badge` is never reset on upsert.
- `saved_search_articles` links each `(saved_search_id, article_id)` pair, unlocking all existing `ArticleFilter.SavedSearches` capabilities: tag filtering, unread/starred badge counts, in-tag search, mark-all-read, and next/previous article navigation.

## Sync and cleanup

- **New and updated entries:** `MinifluxAccountDelegate.saveEntries` upserts each entry's tags and removes any stale tag links for that article (`deleteEntryBySavedSearchIDs` or `deleteAllForArticle` when empty).
- **Backfilling existing accounts:** `refreshStarredEntries` and `refreshUnreadEntries` already receive full `Entry` objects (including `tags`) from `GET /v1/entries`. Keeping those `Entry` instances and running `syncEntryTags` after `fetchMissingEntries` populates tags for already-cached unread and starred articles on the next refresh with zero extra HTTP requests. `ArticleRecords.existingIDs` filters to articles present in `articles` before inserting into `saved_search_articles`.
- **Pruning unused tags:** After each refresh, `savedSearchRecords.deleteUnused()` removes any `saved_searches` row with no remaining entries in `saved_search_articles` (for example, after tags are removed from entries or old read articles are auto-deleted).

## UI and filtering

- **Sidebar:** `Source.savedSearchNavTitle` maps `Source.MINIFLUX` and `Source.MINIFLUX_TOKEN` to `Tags` (`R.string.miniflux_nav_headline_tags`). Synced tags appear under a collapsible **Tags** section in the feed drawer / pinned sidebar with unread and starred counts. Selecting a tag filters the article list via `ArticleFilter.SavedSearches`.
- **Top bar title:** `ArticleScreen` passes `allSavedSearches` to `ArticleListTopBar` so the active tag title stays visible even after its unread count drops to zero.
- **Article reader header:** `ArticleDetailScreen` resolves the current article's tags from `ArticleViewModel.getArticleLabels` and `savedSearches`, and `ArticleHeader` renders them as a `FlowRow` of tappable `SuggestionChip` pills beneath the feed name. Tapping a tag closes the article and switches `ArticleScreen` to filter by that tag via `pendingSavedSearchID` in `App`.

## Files changed

- `minifluxclient/src/main/java/com/jocmp/minifluxclient/Entry.kt`: Added `val tags: List<String>? = null`.
- `minifluxclient/src/main/java/com/jocmp/minifluxclient/Miniflux.kt`: Added `@Query("tags") tags: List<String>? = null` to `entries`, `feedEntries`, and `categoryEntries`.
- `minifluxclient/src/test/java/com/jocmp/minifluxclient/MinifluxTest.kt`: Added JSON deserialization test for `Entry.tags`.
- `capy/src/main/sqldelight/com/jocmp/capy/db/saved_searches.sq`: Changed `upsert` to `ON CONFLICT DO UPDATE` and added `upsertIfMissing`, `deleteAllForArticle`, and `deleteUnused`.
- `capy/src/main/sqldelight/com/jocmp/capy/db/articles.sq`: Added `existingIDs` query.
- `capy/src/main/java/com/jocmp/capy/persistence/SavedSearchRecords.kt`: Added `upsertIfMissing`, `removeAllForArticle`, and `deleteUnused`.
- `capy/src/main/java/com/jocmp/capy/persistence/ArticleRecords.kt`: Added chunked `existingIDs` lookup.
- `capy/src/main/java/com/jocmp/capy/accounts/miniflux/MinifluxAccountDelegate.kt`: Retained full `Entry` lists from starred/unread fetches, persisted normalized tags in `saveEntries` and `syncEntryTags`, and pruned unused tags on refresh.
- `capy/src/test/java/com/jocmp/capy/accounts/miniflux/MinifluxAccountDelegateTest.kt`, `capy/src/test/java/com/jocmp/capy/persistence/SavedSearchRecordsTest.kt`: Added unit tests for tag syncing, case-insensitive deduplication, stale tag removal, and unused tag pruning.
- `app/src/main/java/com/capyreader/app/ui/SourceNavigationTitleExt.kt`, `app/src/main/res/values/strings.xml`: Added the `Tags` section title for Miniflux accounts.
- `app/src/main/java/com/capyreader/app/ui/articles/reader/ArticleHeader.kt`, `ArticleReaderContent.kt`, `detail/ArticleReader.kt`, `detail/ArticleView.kt`, `ArticleDetailScreen.kt`, `ArticleScreen.kt`, `App.kt`: Rendered tappable tag chips in the article header, wired tag selection back to `ArticleScreen`, and passed `allSavedSearches` to `ArticleListTopBar`.
