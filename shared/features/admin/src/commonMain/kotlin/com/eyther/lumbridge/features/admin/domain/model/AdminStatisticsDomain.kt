package com.eyther.lumbridge.features.admin.domain.model

/**
 * How many people and households use Loom. Totals only: nothing here can describe one person.
 *
 * @param people Every account, in a household or not.
 * @param weeklyHouseholds How many of today's households already existed in each of the last twelve
 * weeks, oldest first.
 */
data class AdminStatisticsDomain(
    val people: Long,
    val newPeople: Long,
    val activePeople: Long,
    val households: Long,
    val newHouseholds: Long,
    val householdMembers: Long,
    val weeklyHouseholds: List<Long>,
    val householdsUsing: HouseholdUsageDomain,
) {
    val activePeoplePercent: Int = activePeople.percentOf(people)

    // One decimal, as a whole number of tenths.
    val peoplePerHouseholdTenths: Long = when (households) {
        0L -> 0L
        else -> (householdMembers * 10 + households / 2) / households
    }

    /** The share of households that used something, as a whole percentage. */
    fun usagePercent(count: Long): Int = count.percentOf(households)
}
