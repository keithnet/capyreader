package com.jocmp.capy

import kotlinx.serialization.Serializable
import java.time.OffsetDateTime

@Serializable
enum class DateRangeUnit {
    HOURS,
    DAYS,
    WEEKS,
    MONTHS,
}

@Serializable
sealed interface DateRange {
    @Serializable
    data class Last(val amount: Int, val unit: DateRangeUnit) : DateRange

    @Serializable
    data object PreviousMonth : DateRange

    /**
     * Resolves the inclusive start and optional exclusive end (epoch seconds) relative to [anchor].
     */
    fun toBounds(anchor: OffsetDateTime): Pair<Long, Long?> {
        return when (this) {
            is Last -> {
                val safeAmount = amount.coerceAtLeast(1).toLong()
                val start = when (unit) {
                    DateRangeUnit.HOURS -> anchor.minusHours(safeAmount)
                    DateRangeUnit.DAYS -> anchor.minusDays(safeAmount)
                    DateRangeUnit.WEEKS -> anchor.minusWeeks(safeAmount)
                    DateRangeUnit.MONTHS -> anchor.minusMonths(safeAmount)
                }
                start.toEpochSecond() to null
            }

            PreviousMonth -> {
                val startOfThisMonth = anchor
                    .toLocalDate()
                    .withDayOfMonth(1)
                    .atStartOfDay(anchor.offset)
                    .toOffsetDateTime()
                val startOfPreviousMonth = startOfThisMonth.minusMonths(1)
                startOfPreviousMonth.toEpochSecond() to startOfThisMonth.toEpochSecond()
            }
        }
    }
}

@Serializable
data class DateSearchFolder(
    val id: String,
    val name: String,
    val range: DateRange,
    val enabled: Boolean = true,
) {
    companion object {
        val defaults: List<DateSearchFolder> = listOf(
            DateSearchFolder(
                id = "preset_48h",
                name = "48 hours",
                range = DateRange.Last(48, DateRangeUnit.HOURS),
                enabled = false,
            ),
            DateSearchFolder(
                id = "preset_72h",
                name = "72 hours",
                range = DateRange.Last(72, DateRangeUnit.HOURS),
                enabled = false,
            ),
            DateSearchFolder(
                id = "preset_1w",
                name = "One week",
                range = DateRange.Last(1, DateRangeUnit.WEEKS),
                enabled = false,
            ),
            DateSearchFolder(
                id = "preset_1m",
                name = "One month",
                range = DateRange.Last(1, DateRangeUnit.MONTHS),
                enabled = false,
            ),
            DateSearchFolder(
                id = "preset_last_month",
                name = "Last month",
                range = DateRange.PreviousMonth,
                enabled = false,
            ),
        )
    }
}
