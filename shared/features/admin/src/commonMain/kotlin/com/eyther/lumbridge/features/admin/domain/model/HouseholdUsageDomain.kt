package com.eyther.lumbridge.features.admin.domain.model



/** How many households used each part of Loom in the last thirty days. */
data class HouseholdUsageDomain(
    val shopping: Long,
    val money: Long,
    val tasks: Long,
    val news: Long,
)
