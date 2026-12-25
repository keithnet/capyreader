# Date Search Folders

Custom date search folders extend the built-in **Today** (last 24 hours) sidebar filter with user-configurable time windows such as 48 hours, 72 hours, one week, one month, last month, or any custom rolling range. They can be toggled on/off, added, or removed from **Settings › Article List › Date search folders** and are available for all account sources.

## Model

`capy/src/main/java/com/jocmp/capy/DateSearchFolder.kt`

- `DateRangeUnit` — `HOURS`, `DAYS`, `WEEKS`, `MONTHS`.
- `DateRange` (`@Serializable sealed interface`):
  - `Last(amount: Int, unit: DateRangeUnit)` — rolling window ending at the anchor instant (`publishedSince = anchor - amount unit`, `publishedBefore = null`). `amount` is coerced to at least `1`.
  - `PreviousMonth` — bounded previous calendar month in the anchor's offset (`publishedSince = start of previous month`, `publishedBefore = start of current month`, exclusive).
  - `toBounds(anchor: OffsetDateTime): Pair<Long, Long?>` resolves `(publishedSince, publishedBefore)` in epoch seconds.
- `DateSearchFolder(id, name, range, enabled = true)` — persisted as JSON in `AppPreferences.dateSearchFolders`.
- `DateSearchFolder.defaults` seeds five presets, all disabled by default so the sidebar stays clean until a user turns them on:
  - `preset_48h` — 48 hours (`Last(48, HOURS)`)
  - `preset_72h` — 72 hours (`Last(72, HOURS)`)
  - `preset_1w` — One week (`Last(1, WEEKS)`)
  - `preset_1m` — One month (`Last(1, MONTHS)`)
  - `preset_last_month` — Last month (`PreviousMonth`)

## Filtering & Persistence

- `ArticleFilter.Today` is kept as-is for backwards compatibility with existing persisted filters.
- `ArticleFilter.DateRange(folderID, range, dateRangeStatus)` carries both `folderID` (for title lookup and sidebar selection) and `range` (so paging, neighbor, position, count, and mark-all-read queries don't need preference lookups).
- `capy/src/main/sqldelight/com/jocmp/capy/db/articlesByStatus.sq` adds an optional upper bound predicate to all 9 queries:
  ```sql
  AND (articles.published_at < :publishedBefore OR :publishedBefore IS NULL)
  ```
- `capy/src/main/java/com/jocmp/capy/persistence/articles/ByDateRange.kt` mirrors `ByToday` and supports `all`, `unreadArticleIDs`, `count`, `neighbors`, and `position` using `range.toBounds(since ?: OffsetDateTime.now())`.
- `ByArticleStatus` and `ByToday` pass `publishedBefore = null`.
- `ArticleRecords` delegates `ArticleFilter.DateRange` to `byDateRange` and exposes `countDateRange(range, status)`, wrapped by `Account.countDateRange(...)` in `AccountCountExt.kt`.
- `ReaderAccountDelegate` maps `ArticleFilter.DateRange` to `Read()`.

## Preferences

In `app/src/main/java/com/capyreader/app/preferences/AppPreferences.kt`:

- `showTodayFolder: Preference<Boolean>` — key `"show_today_folder"`, default `true`.
- `dateSearchFolders: Preference<List<DateSearchFolder>>` — key `"date_search_folders"`, JSON-serialized, default `DateSearchFolder.defaults`, falling back to `DateSearchFolder.defaults` on decode error.

## Sidebar, Paging & UI Wiring

- `SidebarItem.buildList(...)` accepts `showToday: Boolean` and `dateSearchFolders: List<DateSearchFolder>`, inserting `Today` (when enabled) followed by each enabled date folder so swipe-up / next-filter navigation matches drawer order.
- `ArticlePagerFactory` handles `ArticleFilter.DateRange` via `dateRangeSource(...)`.
- `ArticleScreenViewModel` exposes:
  - `showTodayFolder: StateFlow<Boolean>`
  - `allDateSearchFolders: StateFlow<List<DateSearchFolder>>` (used by `FilterAppBarTitle` to resolve the folder name)
  - `dateSearchFolders: Flow<List<DateSearchFolder>>` (enabled folders only, for the drawer)
  - `dateSearchFolderCounts: Flow<Map<String, Long>>` (recomputed when `_counts`, `filter`, or `dateSearchFolders` changes)
  - `selectDateSearchFolder(folder)`
- `FeedList` conditionally renders **Today** when `showToday` is true and renders each enabled date folder directly below it with `Icons.Rounded.DateRange`, count badge, selected state, and long-click `MarkAllReadMenu`.
- `FilterAppBarTitle` resolves `ArticleFilter.DateRange` against `allDateSearchFolders` by `folderID`.

## Settings UI

`app/src/main/java/com/capyreader/app/ui/settings/datefolders/`

Follows the same `Dialog` + `DialogCard` pattern as `FiltersItem` / `FiltersView`:

- `DateFoldersItem` — settings row under **Article List** (`Setting.DATE_SEARCH_FOLDERS`, available for all account sources).
- `DateFoldersView` — dialog containing:
  - **Today** row with a `Switch` toggling `showTodayFolder`.
  - One row per `DateSearchFolder` showing its name, formatted range subtitle, enable/disable `Switch`, and remove (`Icons.Rounded.Close`) button.
  - Bottom form to add a custom rolling folder: optional name (defaults to formatted `"Last <n> <unit>"`), numeric amount, unit dropdown (`Hours`, `Days`, `Weeks`, `Months`), and add (`Icons.Rounded.Add`) button. Newly added folders start enabled with a random UUID id.
- Actions live on `GeneralSettingsViewModel`: `updateShowTodayFolder`, `toggleDateSearchFolder`, `addDateSearchFolder`, and `removeDateSearchFolder`.

## Strings

Defined in `app/src/main/res/values/strings.xml` under `date_folders_*` and `date_unit_*`.

## Tests

`capy/src/test/java/com/jocmp/capy/articles/DateSearchFolderTest.kt` covers:

- `DateRange.Last.toBounds` for hours, weeks, and months.
- `DateRange.PreviousMonth.toBounds` for exact month boundaries.
- JSON serialization round-trip of `List<DateSearchFolder>`.
- `SidebarItem.buildList` honoring `showToday = false` and filtering disabled folders.

Verify with:

```powershell
.\gradlew.bat :capy:test :app:compileFreeDebugKotlin --no-daemon
```
