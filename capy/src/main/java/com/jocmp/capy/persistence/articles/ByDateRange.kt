package com.jocmp.capy.persistence.articles

import app.cash.sqldelight.Query
import com.jocmp.capy.Article
import com.jocmp.capy.ArticlePosition
import com.jocmp.capy.ArticleStatus
import com.jocmp.capy.DateRange
import com.jocmp.capy.MarkRead
import com.jocmp.capy.articles.SortOrder
import com.jocmp.capy.db.Database
import com.jocmp.capy.persistence.listMapper
import com.jocmp.capy.persistence.toStatusPair
import java.time.OffsetDateTime

class ByDateRange(private val database: Database) {
    fun all(
        range: DateRange,
        status: ArticleStatus,
        query: String? = null,
        limit: Long,
        offset: Long,
        sortOrder: SortOrder,
        since: OffsetDateTime?,
    ): Query<Article> {
        val (read, starred) = status.toStatusPair
        val (publishedSince, publishedBefore) = range.toBounds(since ?: OffsetDateTime.now())
        val queries = database.articlesByStatusQueries

        return if (isNewestFirst(sortOrder)) {
            queries.allNewestFirst(
                read = read,
                starred = starred,
                limit = limit,
                offset = offset,
                lastReadAt = mapLastRead(read, since),
                lastUnstarredAt = mapLastUnstarred(starred, since),
                publishedSince = publishedSince,
                publishedBefore = publishedBefore,
                query = query,
                mapper = ::listMapper
            )
        } else {
            queries.allOldestFirst(
                read = read,
                starred = starred,
                limit = limit,
                offset = offset,
                lastReadAt = mapLastRead(read, since),
                lastUnstarredAt = mapLastUnstarred(starred, since),
                publishedSince = publishedSince,
                publishedBefore = publishedBefore,
                query = query,
                mapper = ::listMapper
            )
        }
    }

    fun unreadArticleIDs(
        dateRange: DateRange,
        status: ArticleStatus,
        range: MarkRead,
        sortOrder: SortOrder,
        query: String?,
        since: OffsetDateTime? = null,
    ): Query<String> {
        val (_, starred) = status.toStatusPair
        val (afterArticleID, beforeArticleID) = range.toPair
        val (publishedSince, publishedBefore) = dateRange.toBounds(since ?: OffsetDateTime.now())

        return database.articlesByStatusQueries.findArticleIDs(
            starred = starred,
            afterArticleID = afterArticleID,
            beforeArticleID = beforeArticleID,
            publishedSince = publishedSince,
            publishedBefore = publishedBefore,
            newestFirst = isNewestFirst(sortOrder),
            query = query,
        )
    }

    fun count(
        range: DateRange,
        status: ArticleStatus,
        query: String? = null,
        since: OffsetDateTime? = null
    ): Query<Long> {
        val (read, starred) = status.toStatusPair
        val (publishedSince, publishedBefore) = range.toBounds(since ?: OffsetDateTime.now())

        return database.articlesByStatusQueries.countAll(
            read = read,
            starred = starred,
            query = query,
            lastReadAt = mapLastRead(read, since),
            lastUnstarredAt = mapLastUnstarred(starred, since),
            publishedSince = publishedSince,
            publishedBefore = publishedBefore,
        )
    }

    fun neighbors(
        range: DateRange,
        status: ArticleStatus,
        sortOrder: SortOrder,
        since: OffsetDateTime?,
        articleID: String,
        query: String? = null,
    ): Pair<String?, String?> {
        val (read, starred) = status.toStatusPair
        val newestFirst = isNewestFirst(sortOrder)
        val queries = database.articlesByStatusQueries
        val (publishedSince, publishedBefore) = range.toBounds(since ?: OffsetDateTime.now())

        val findBefore =
            if (newestFirst) queries::articleBeforeNewestFirst else queries::articleBeforeOldestFirst
        val findAfter =
            if (newestFirst) queries::articleAfterNewestFirst else queries::articleAfterOldestFirst

        val previous = findBefore(
            articleID,
            read,
            mapLastRead(read, since),
            starred,
            mapLastUnstarred(starred, since),
            publishedSince,
            publishedBefore,
            query,
        ).executeAsOneOrNull()

        val next = findAfter(
            articleID,
            read,
            mapLastRead(read, since),
            starred,
            mapLastUnstarred(starred, since),
            publishedSince,
            publishedBefore,
            query,
        ).executeAsOneOrNull()

        return previous to next
    }

    fun position(
        range: DateRange,
        status: ArticleStatus,
        sortOrder: SortOrder,
        since: OffsetDateTime?,
        articleID: String,
        query: String? = null,
    ): ArticlePosition? {
        val (read, starred) = status.toStatusPair
        val (publishedSince, publishedBefore) = range.toBounds(since ?: OffsetDateTime.now())
        val row = database.articlesByStatusQueries.articlePosition(
            newestFirst = isNewestFirst(sortOrder),
            articleID = articleID,
            read = read,
            lastReadAt = mapLastRead(read, since),
            starred = starred,
            lastUnstarredAt = mapLastUnstarred(starred, since),
            publishedSince = publishedSince,
            publishedBefore = publishedBefore,
            query = query,
        ).executeAsOneOrNull() ?: return null

        if ((row.contains_anchor ?: 0L) <= 0L || row.total <= 0L) {
            return null
        }

        return ArticlePosition(
            index = ((row.before_count ?: 0L) + 1).toInt(),
            total = row.total.toInt(),
        )
    }
}
