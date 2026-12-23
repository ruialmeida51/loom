package com.eyther.lumbridge.features.household.domain.model

/**
 * @param imagePath The household's stored picture, or null for its initial badge.
 */
data class HouseholdDomain(
    val id: String,
    val name: String,
    val currency: String,
    val timeZone: String,
    val imagePath: String? = null,
)
