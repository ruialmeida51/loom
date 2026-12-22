package com.eyther.lumbridge.features.household.domain.model

import kotlin.time.Instant

/** Legacy hash-only invitations can be replaced, but their original code cannot be recovered. */
data class HouseholdInvitationDomain(
    val id: String,
    val version: Long,
    val code: String?,
    val expiresAt: Instant,
    val reusable: Boolean,
)
