package com.capyreader.app.preferences

import androidx.preference.PreferenceManager
import com.jocmp.capy.ArticleStatus
import com.jocmp.capy.articles.SortOrder
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class AppPreferencesTest {
    private lateinit var appPreferences: AppPreferences

    @Before
    fun setUp() {
        appPreferences = AppPreferences(RuntimeEnvironment.getApplication()).also {
            it.clearAll()
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `sort order defaults to newest first for each status`() {
        ArticleStatus.entries.forEach { status ->
            assertEquals(
                SortOrder.NEWEST_FIRST,
                appPreferences.articleListOptions.getSortOrder(status).get()
            )
        }
    }

    @Test
    fun `sort order falls back to the legacy sort order`() {
        PreferenceManager.getDefaultSharedPreferences(RuntimeEnvironment.getApplication())
            .edit()
            .putString("article_list_sort_order", SortOrder.OLDEST_FIRST.name)
            .commit()

        ArticleStatus.entries.forEach { status ->
            assertEquals(
                SortOrder.OLDEST_FIRST,
                appPreferences.articleListOptions.getSortOrder(status).get()
            )
        }
    }

    @Test
    fun `sort order is independent per status`() {
        appPreferences.articleListOptions.getSortOrder(ArticleStatus.UNREAD).set(SortOrder.OLDEST_FIRST)

        assertEquals(
            SortOrder.NEWEST_FIRST,
            appPreferences.articleListOptions.getSortOrder(ArticleStatus.ALL).get()
        )
        assertEquals(
            SortOrder.OLDEST_FIRST,
            appPreferences.articleListOptions.getSortOrder(ArticleStatus.UNREAD).get()
        )
        assertEquals(
            SortOrder.NEWEST_FIRST,
            appPreferences.articleListOptions.getSortOrder(ArticleStatus.STARRED).get()
        )
    }

    @Test
    fun `layout preferences default and persist updates`() {
        assertFalse(appPreferences.singlePaneArticles.get())
        assertFalse(appPreferences.singlePaneSettings.get())
        assertTrue(appPreferences.openExternalLinksAdjacent.get())
        assertFalse(appPreferences.fullWidthMediaCaptions.get())
        assertFalse(appPreferences.pinFeedList.get())
        assertFalse(appPreferences.articleListOptions.showReadToggle.get())
        assertEquals(AppPreferences.ARTICLE_WIDTH_AUTO, appPreferences.readerOptions.articleWidthPercent.get())

        appPreferences.singlePaneArticles.set(true)
        appPreferences.singlePaneSettings.set(true)
        appPreferences.openExternalLinksAdjacent.set(false)
        appPreferences.fullWidthMediaCaptions.set(true)
        appPreferences.pinFeedList.set(true)
        appPreferences.articleListOptions.showReadToggle.set(true)
        appPreferences.readerOptions.articleWidthPercent.set(80)

        assertTrue(appPreferences.singlePaneArticles.get())
        assertTrue(appPreferences.singlePaneSettings.get())
        assertFalse(appPreferences.openExternalLinksAdjacent.get())
        assertTrue(appPreferences.fullWidthMediaCaptions.get())
        assertTrue(appPreferences.pinFeedList.get())
        assertTrue(appPreferences.articleListOptions.showReadToggle.get())
        assertEquals(80, appPreferences.readerOptions.articleWidthPercent.get())
    }
}
