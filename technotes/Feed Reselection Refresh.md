# Feed Reselection Refresh

Clicking a feed, folder, tag/saved search, Today, or Unread/All/Starred item in the feed list now always starts a fresh list session—even when that item is already selected—so articles marked as read during the current session are immediately hidden, matching the behavior of switching away and back.

## How it works

- Previously, `ArticleScreen` guarded `selectFilter`, `selectFeed`, `selectFolder`, `selectSavedSearch`, and `selectToday` with `if (!filter.is...Selected(...))`, only closing the drawer when tapping the active item.
- Removing those guards routes re-selection through `openDrawerSelection`, which closes any open article, scrolls back to the top, closes the modal drawer (when unpinned), and invokes the ViewModel's `select*` method.
- `ArticleScreenViewModel.startListSession` advances `listSession.since` to at least `OffsetDateTime.now().plusSeconds(1)` (and strictly past the previous `since`), updating `articleCutoff` and producing a new `ArticlePagerKey` so `_articleList` rebuilds with a cutoff after any previously marked-read articles (`last_read_at >= since` no longer matches them).

## Files changed

- `app/src/main/java/com/capyreader/app/ui/articles/ArticleScreen.kt`: Removed the already-selected guards on drawer selection handlers and scrolled to the top inside `openDrawerSelection`.
- `app/src/main/java/com/capyreader/app/ui/articles/ArticleScreenViewModel.kt`: Ensured `startListSession` produces a strictly newer `since` timestamp so repeated taps always rebuild the pager.
- `app/src/test/java/com/capyreader/app/ui/articles/ArticleScreenViewModelTest.kt`: Added a unit test verifying re-selecting the active feed advances `articleCutoff` and emits a fresh `ArticleListPage`.
