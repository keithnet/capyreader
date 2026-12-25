package com.jocmp.capy

suspend fun Account.countToday(status: ArticleStatus) = articleRecords.countToday(status)

suspend fun Account.countDateRange(range: DateRange, status: ArticleStatus) =
    articleRecords.countDateRange(range, status)
