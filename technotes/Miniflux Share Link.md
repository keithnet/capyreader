# Miniflux Share Link

Miniflux accounts can share articles using Miniflux's public share link (`BASE_URL/share/<share_code>`) in addition to the original article URL.

## API and URL construction

- `POST /v1/entries/{entryID}/share` creates (HTTP `201`) or returns an existing (HTTP `200`) `share_code` in `ShareEntryResponse`.
- `DELETE /v1/entries/{entryID}/share` is also exposed on `Miniflux.unshareEntry` for completeness.
- `minifluxShareURL` strips the trailing `/v1` API prefix from the account's configured `url` (preserving any custom base path, e.g., `https://example.org/miniflux/v1/` → `https://example.org/miniflux/share/<share_code>`).

## UI behavior

- `Source.supportsShareCode` is enabled for `Source.MINIFLUX` and `Source.MINIFLUX_TOKEN`.
- **Reader (`ArticleBottomBar`):** On Miniflux accounts, tapping the Share icon opens a menu with **Share article** (original link) and **Share Miniflux link**. Selecting **Share Miniflux link** calls `Account.createShareLink(articleID)` on IO and opens the Android share sheet with the public share URL (or shows a snackbar on failure). Non-Miniflux accounts retain one-tap sharing.
- **Article list (`ArticleActionMenu`):** Long-pressing an article on Miniflux accounts shows **Share Miniflux link** beneath **Share article**.

## Files changed

- `minifluxclient/src/main/java/com/jocmp/minifluxclient/ShareEntryResponse.kt`, `Miniflux.kt`, `MinifluxTest.kt`: Added `ShareEntryResponse`, `shareEntry`, `unshareEntry`, and JSON parsing test.
- `capy/src/main/java/com/jocmp/capy/accounts/Source.kt`, `AccountDelegate.kt`, `Account.kt`, `accounts/MinifluxExt.kt`, `accounts/miniflux/MinifluxAccountDelegate.kt`, `MinifluxAccountDelegateTest.kt`: Added `supportsShareCode`, `createShareLink`, `minifluxShareURL`, and unit tests.
- `app/src/main/java/com/capyreader/app/ui/articles/ArticleActions.kt`, `ArticleViewModel.kt`, `ArticleScreenViewModel.kt`, `ArticleDetailScreen.kt`, `ArticleScreen.kt`, `detail/ArticleBottomBar.kt`, `list/ArticleActionMenu.kt`, `app/src/main/res/values/strings.xml`: Wired `createShareLink` into the reader bottom bar and article list action menu.
