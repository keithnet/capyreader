package com.jocmp.capy.persistence.articles

import app.cash.sqldelight.Query
import com.jocmp.capy.Article
import com.jocmp.capy.ArticlePosition
import com.jocmp.capy.ArticleStatus
import com.jocmp.capy.MarkRead
import com.jocmp.capy.articles.SortOrder
import com.jocmp.capy.db.Database
import com.jocmp.capy.persistence.listMapper
import com.jocmp.capy.persistence.toStatusPair
import java.time.OffsetDateTime

class ByArticleStatus(private val database: Database) {
    fun all(
        status: ArticleStatus,
        query: String? = null,
        limit: Long,
        offset: Long,
        sortOrder: SortOrder,
        since: OffsetDateTime? = null
    ): Query<Article> {
        val (read, starred) = status.toStatusPair
        val queries = database.articlesByStatusQueries

        return if (isNewestFirst(sortOrder)) {
            queries.allNewestFirst(
                read = read,
                starred = starred,
                limit = limit,
                offset = offset,
                lastReadAt = mapLastRead(read, since),
                lastUnstarredAt = mapLastUnstarred(starred, since),
                publishedSince = null,
                publishedBefore = null,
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
                publishedSince = null,
                publishedBefore = null,
                query = query,
                mapper = ::listMapper
            )
        }
    }

    fun unreadArticleIDs(
        status: ArticleStatus,
        range: MarkRead,
        sortOrder: SortOrder,
        query: String?,
    ): Query<String> {
        val (_, starred) = status.toStatusPair
        val (afterArticleID, beforeArticleID) = range.toPair

        return database.articlesByStatusQueries.findArticleIDs(
            starred = starred,
            afterArticleID = afterArticleID,
            beforeArticleID = beforeArticleID,
            publishedSince = null,
            publishedBefore = null,
            newestFirst = isNewestFirst(sortOrder),
            query = query,
        )
    }

    fun neighbors(
        status: ArticleStatus,
        sortOrder: SortOrder,
        since: OffsetDateTime?,
        articleID: String,
        publishedSince: Long? = null,
        query: String? = null,
    ): Pair<String?, String?> {
        val (read, starred) = status.toStatusPair
        val newestFirst = isNewestFirst(sortOrder)
        val queries = database.articlesByStatusQueries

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
            null,
            query,
        ).executeAsOneOrNull()

        val next = findAfter(
            articleID,
            read,
            mapLastRead(read, since),
            starred,
            mapLastUnstarred(starred, since),
            publishedSince,
            null,
            query,
        ).executeAsOneOrNull()

        return previous to next
    }

    fun position(
        status: ArticleStatus,
        sortOrder: SortOrder,
        since: OffsetDateTime?,
        articleID: String,
        publishedSince: Long? = null,
        query: String? = null,
    ): ArticlePosition? {
        val (read, starred) = status.toStatusPair
        val row = database.articlesByStatusQueries.articlePosition(
            newestFirst = isNewestFirst(sortOrder),
            articleID = articleID,
            read = read,
            lastReadAt = mapLastRead(read, since),
            starred = starred,
            lastUnstarredAt = mapLastUnstarred(starred, since),
            publishedSince = publishedSince,
            publishedBefore = null,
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

    fun maxArrivedAt(): Long? {
        return database.articlesQueries.lastUpdatedAt().executeAsOne().MAX
    }

    fun count(
        status: ArticleStatus,
        query: String? = null,
        since: OffsetDateTime? = null
    ): Query<Long> {
        val (read, starred) = status.toStatusPair

        return database.articlesByStatusQueries.countAll(
            read = read,
            starred = starred,
            query = query,
            lastReadAt = mapLastRead(read, since),
            lastUnstarredAt = mapLastUnstarred(starred, since),
            publishedSince = null,
            publishedBefore = null,
        )
    }
}
