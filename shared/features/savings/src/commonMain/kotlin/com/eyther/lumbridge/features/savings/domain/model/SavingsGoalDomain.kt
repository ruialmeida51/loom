package com.eyther.lumbridge.features.savings.domain.model

import com.eyther.lumbridge.core.domain.errors.requireDomain
import com.eyther.lumbridge.features.savings.domain.errors.SavingsError
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlinx.datetime.plus

/**
 * Something the home saves for. Loom only keeps count: the money stays in people's own banks.
 *
 * @param targetMonth The first day of the month it should be ready by.
 * @param entries Newest first.
 * @param version 0 until the server has it.
 */
data class SavingsGoalDomain(
    val id: String,
    val name: String,
    val icon: SavingsIconDomain = SavingsIconDomain.TRIP,
    val targetMinor: Long? = null,
    val targetMonth: LocalDate? = null,
    val remindMonthly: Boolean = false,
    val entries: List<SavingsEntryDomain> = emptyList(),
    val schedules: List<SavingsScheduleDomain> = emptyList(),
    val version: Long = 0,
) {
    val isNew: Boolean = version == 0L
    val savedMinor: Long = entries.sumOf { it.amountMinor }
    val reached: Boolean = targetMinor != null && savedMinor >= targetMinor
    val remainingMinor: Long? = targetMinor?.let { maxOf(it - savedMinor, 0) }

    // How much of the goal is there, from 0 to 1, or null for one without an amount.
    val progress: Float? = targetMinor?.let { target ->
        (savedMinor.toFloat() / target).coerceIn(0f, 1f)
    }

    // The day the money last came up to the goal, or null while it isn't there.
    val reachedOn: LocalDate? = if (reached) entries.reachedOn(target = targetMinor ?: 0) else null

    /** Each person's own total, biggest first. Somebody who took everything back is left out. */
    fun savedByMember(): List<Pair<String, Long>> =
        entries
            .groupBy { it.memberId }
            .map { (memberId, own) -> memberId to own.sumOf { it.amountMinor } }
            .filter { (_, saved) -> saved != 0L }
            .sortedByDescending { (_, saved) -> saved }

    /** What to put aside each month to be ready in time, in whole units, or null without a plan. */
    fun monthlyMinor(today: LocalDate): Long? {
        val left = remainingMinor ?: return null
        val month = targetMonth ?: return null
        if (left == 0L) return null
        val months = (month.year - today.year) * MONTHS + month.month.number - today.month.number
        return ceilToUnit(minor = divideUp(value = left, by = maxOf(months, 1).toLong()))
    }

    /** The month it should have been ready by is over, and it isn't. */
    fun isOverdue(today: LocalDate): Boolean {
        if (targetMinor == null || targetMonth == null || reached) return false
        return targetMonth.plus(1, DateTimeUnit.MONTH) <= today
    }

    fun validated(): SavingsGoalDomain {
        requireDomain(name.isNotBlank()) { SavingsError.NameMissing() }
        requireDomain(targetMinor == null || targetMinor > 0) { SavingsError.InvalidAmount() }
        return copy(name = name.trim())
    }

    companion object {
        const val MAX_NAME_LENGTH = 60
        private const val MONTHS = 12
        private const val MINOR_PER_UNIT = 100L

        /** One person's part of a monthly amount, in whole units. */
        fun shareMinor(monthlyMinor: Long, people: Int): Long =
            ceilToUnit(minor = divideUp(value = monthlyMinor, by = maxOf(people, 1).toLong()))

        private fun ceilToUnit(minor: Long): Long =
            divideUp(value = minor, by = MINOR_PER_UNIT) * MINOR_PER_UNIT

        private fun divideUp(value: Long, by: Long): Long = (value + by - 1) / by
    }
}

// Oldest first, starting over whenever money taken out drops below the target again.
private fun List<SavingsEntryDomain>.reachedOn(target: Long): LocalDate? {
    var total = 0L
    var reachedOn: LocalDate? = null
    asReversed().forEach { entry ->
        val before = total
        total += entry.amountMinor
        if (before < target && total >= target) reachedOn = entry.happenedOn
    }
    return reachedOn
}
