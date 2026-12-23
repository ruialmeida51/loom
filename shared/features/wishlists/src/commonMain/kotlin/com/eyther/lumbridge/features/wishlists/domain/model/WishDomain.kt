package com.eyther.lumbridge.features.wishlists.domain.model

import com.eyther.lumbridge.core.domain.errors.requireDomain
import com.eyther.lumbridge.features.wishlists.domain.errors.WishlistsError
import kotlinx.datetime.LocalDate

/**
 * Something somebody would like.
 *
 * @param claims Who is getting it. Null for its owner, who is never told: the server leaves it out
 *   whether or not anything was taken, until the givers choose to show it.
 * @param removed Taken off the list by its owner after the signed-in person had taken it.
 * @param version 0 until the server has it.
 */
data class WishDomain(
    val id: String,
    val ownerId: String,
    val title: String,
    val detail: String = "",
    val link: String = "",
    val priceMinor: Long? = null,
    val createdOn: LocalDate? = null,
    val received: Boolean = false,
    val removed: Boolean = false,
    val revealed: Boolean = false,
    val canReveal: Boolean = false,
    val claims: List<WishClaimDomain>? = null,
    val version: Long = 0,
) {
    val isNew: Boolean = version == 0L
    val promisedMinor: Long = claims.orEmpty().sumOf { it.amountMinor ?: 0 }

    // Several people each paying a part, rather than one person getting it.
    val chippedIn: Boolean = claims.orEmpty().any { it.amountMinor != null }
    val taken: Boolean = !claims.isNullOrEmpty()

    fun othersClaims(userId: String): List<WishClaimDomain> =
        claims.orEmpty().filter { it.userId != userId }

    fun claimOf(userId: String): WishClaimDomain? = claims?.firstOrNull { it.userId == userId }

    /** What somebody could still promise, on top of or instead of what they promised before. */
    fun openMinor(userId: String): Long {
        val mine = claimOf(userId = userId)?.amountMinor ?: 0
        // The owner may have lowered the price below what was already promised.
        return maxOf((priceMinor ?: 0) - promisedMinor + mine, 0)
    }

    fun validated(): WishDomain {
        requireDomain(title.isNotBlank()) { WishlistsError.TitleMissing() }
        requireDomain(priceMinor == null || priceMinor > 0) { WishlistsError.InvalidPrice() }
        return copy(title = title.trim(), detail = detail.trim(), link = link.asWebAddress())
    }

    companion object {
        const val MAX_TITLE_LENGTH = 80
        const val MAX_DETAIL_LENGTH = 300
        const val MAX_LINK_LENGTH = 500
    }
}

// Most people paste "ikea.com/lamp" without the start a browser needs.
private fun String.asWebAddress(): String {
    val typed = trim()
    if (typed.isEmpty()) return typed
    val address = if (AnyScheme.containsMatchIn(typed)) typed else "https://$typed"
    requireDomain(WebAddress.matches(address) && address.length <= WishDomain.MAX_LINK_LENGTH) {
        WishlistsError.InvalidLink()
    }
    return address
}

private val AnyScheme = Regex("""^[a-z][a-z\d+.-]*://""", RegexOption.IGNORE_CASE)
private val WebAddress = Regex("""https?://[^\s/]+\.[^\s]+""", RegexOption.IGNORE_CASE)
