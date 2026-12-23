package com.eyther.lumbridge.features.wishlists.domain.model

import com.eyther.lumbridge.core.domain.errors.requireDomain
import com.eyther.lumbridge.features.wishlists.domain.errors.WishlistsError
import kotlinx.datetime.LocalDate

/**
 * An idea for somebody else's present. They never see it.
 *
 * @param shared Whether everyone but [forUserId] sees it, or only its author.
 * @param givenOn When it was given, which moves it to what was given before.
 */
data class GiftIdeaDomain(
    val id: String,
    val authorId: String,
    val forUserId: String,
    val title: String,
    val detail: String = "",
    val shared: Boolean = false,
    val givenOn: LocalDate? = null,
    val version: Long = 0,
) {
    val isNew: Boolean = version == 0L

    fun validated(): GiftIdeaDomain {
        requireDomain(title.isNotBlank()) { WishlistsError.TitleMissing() }
        return copy(title = title.trim(), detail = detail.trim())
    }
}
