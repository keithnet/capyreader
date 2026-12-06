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

class BySavedSearch(private val database: Database) {
    fun all(
        savedSearchID: String,
        status: ArticleStatus,
        query: String? = null,
        since: OffsetDateTime,
        limit: Long,
        sortOrder: SortOrder,
        offset: Long,
    ): Query<Article> {
        val (read, starred) = status.toStatusPair

        val queries = database.articlesBySavedSearchQueries

        return if (isDescendingOrder(sortOrder)) {
            queries.allNewestFirst(
                savedSearchID = savedSearchID,
                query = query,
                read = read,
                starred = starred,
                limit = limit,
                offset = offset,
                lastReadAt = mapLastRead(read, since),
                lastUnstarredAt = mapLastUnstarred(starred, since),
                publishedSince = null,
                mapper = ::listMapper
            )
        } else {
            queries.allOldestFirst(
                savedSearchID = savedSearchID,
                query = query,
                read = read,
                starred = starred,
                limit = limit,
                offset = offset,
                lastReadAt = mapLastRead(read, since),
                lastUnstarredAt = mapLastUnstarred(starred, since),
                publishedSince = null,
                mapper = ::listMapper
            )
        }
    }

    fun unreadArticleIDs(
        status: ArticleStatus,
        savedSearchID: String,
        range: MarkRead,
        sortOrder: SortOrder,
        query: String?,
    ): Query<String> {
        val (_, starred) = status.toStatusPair

        val (afterArticleID, beforeArticleID) = range.toPair

        return database.articlesBySavedSearchQueries.findArticleIDs(
            savedSearchID = savedSearchID,
            starred = starred,
            afterArticleID = afterArticleID,
            beforeArticleID = beforeArticleID,
            publishedSince = null,
            newestFirst = isNewestFirst(sortOrder),
            query = query,
        )
    }

    fun neighbors(
        savedSearchID: String,
        status: ArticleStatus,
        sortOrder: SortOrder,
        since: OffsetDateTime?,
        articleID: String,
        query: String? = null,
    ): Pair<String?, String?> {
        val (read, starred) = status.toStatusPair
        val newestFirst = isNewestFirst(sortOrder)
        val queries = database.articlesBySavedSearchQueries

        val findBefore =
            if (newestFirst) queries::articleBeforeNewestFirst else queries::articleBeforeOldestFirst
        val findAfter =
            if (newestFirst) queries::articleAfterNewestFirst else queries::articleAfterOldestFirst

        val previous = findBefore(
            articleID,
            savedSearchID,
            read,
            mapLastRead(read, since),
            starred,
            mapLastUnstarred(starred, since),
            null,
            query,
        ).executeAsOneOrNull()

        val next = findAfter(
            articleID,
            savedSearchID,
            read,
            mapLastRead(read, since),
            starred,
            mapLastUnstarred(starred, since),
            null,
            query,
        ).executeAsOneOrNull()

        return previous to next
    }

    fun position(
        savedSearchID: String,
        status: ArticleStatus,
        sortOrder: SortOrder,
        since: OffsetDateTime?,
        articleID: String,
        query: String? = null,
    ): ArticlePosition? {
        val (read, starred) = status.toStatusPair
        val row = database.articlesBySavedSearchQueries.articlePosition(
            newestFirst = isNewestFirst(sortOrder),
            articleID = articleID,
            savedSearchID = savedSearchID,
            read = read,
            lastReadAt = mapLastRead(read, since),
            starred = starred,
            lastUnstarredAt = mapLastUnstarred(starred, since),
            publishedSince = null,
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

    fun count(
        savedSearchID: String,
        status: ArticleStatus,
        query: String?,
        since: OffsetDateTime?
    ): Query<Long> {
        val (read, starred) = status.toStatusPair

        return database.articlesBySavedSearchQueries.countAll(
            savedSearchID = savedSearchID,
            query = query,
            read = read,
            starred = starred,
            lastReadAt = mapLastRead(read, since),
            lastUnstarredAt = mapLastUnstarred(starred, since),
            publishedSince = null
        )
    }
}
