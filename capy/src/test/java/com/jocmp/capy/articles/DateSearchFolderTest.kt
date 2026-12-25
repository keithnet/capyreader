package com.jocmp.capy.articles

import com.jocmp.capy.ArticleFilter
import com.jocmp.capy.ArticleStatus
import com.jocmp.capy.DateRange
import com.jocmp.capy.DateRangeUnit
import com.jocmp.capy.DateSearchFolder
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class DateSearchFolderTest {
    private val anchor = OffsetDateTime.of(2026, 12, 25, 15, 0, 0, 0, ZoneOffset.UTC)

    @Test
    fun `last hours bounds`() {
        val (since, before) = DateRange.Last(48, DateRangeUnit.HOURS).toBounds(anchor)

        assertEquals(anchor.minusHours(48).toEpochSecond(), since)
        assertNull(before)
    }

    @Test
    fun `last weeks bounds`() {
        val (since, before) = DateRange.Last(1, DateRangeUnit.WEEKS).toBounds(anchor)

        assertEquals(anchor.minusWeeks(1).toEpochSecond(), since)
        assertNull(before)
    }

    @Test
    fun `last months bounds`() {
        val (since, before) = DateRange.Last(1, DateRangeUnit.MONTHS).toBounds(anchor)

        assertEquals(anchor.minusMonths(1).toEpochSecond(), since)
        assertNull(before)
    }

    @Test
    fun `previous month bounds`() {
        val (since, before) = DateRange.PreviousMonth.toBounds(anchor)

        val expectedStart = OffsetDateTime.of(2026, 11, 1, 0, 0, 0, 0, ZoneOffset.UTC).toEpochSecond()
        val expectedEnd = OffsetDateTime.of(2026, 12, 1, 0, 0, 0, 0, ZoneOffset.UTC).toEpochSecond()

        assertEquals(expectedStart, since)
        assertEquals(expectedEnd, before)
    }

    @Test
    fun `serialization roundtrip`() {
        val folders = DateSearchFolder.defaults.mapIndexed { index, folder ->
            if (index == 0) folder.copy(enabled = true) else folder
        }
        val encoded = Json.encodeToString(folders)
        val decoded = Json.decodeFromString<List<DateSearchFolder>>(encoded)

        assertEquals(folders, decoded)
    }

    @Test
    fun `sidebar respects showToday and enabled date folders`() {
        val enabledFolder = DateSearchFolder(
            id = "48h",
            name = "48 hours",
            range = DateRange.Last(48, DateRangeUnit.HOURS),
            enabled = true,
        )
        val disabledFolder = DateSearchFolder(
            id = "72h",
            name = "72 hours",
            range = DateRange.Last(72, DateRangeUnit.HOURS),
            enabled = false,
        )

        val items = SidebarItem.buildList(
            status = ArticleStatus.ALL,
            showToday = false,
            dateSearchFolders = listOf(enabledFolder, disabledFolder),
        )

        val filters = items.map { it.toFilter(ArticleStatus.ALL) }
        assertEquals(2, filters.size)
        assertIs<ArticleFilter.Articles>(filters[0])
        val dateFilter = filters[1]
        assertIs<ArticleFilter.DateRange>(dateFilter)
        assertEquals("48h", dateFilter.folderID)
    }
}
