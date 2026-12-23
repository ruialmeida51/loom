package com.eyther.lumbridge.games.tidyup.domain.model

/**
 * @param behind the thing it is hidden behind.
 * @param shelf where it lies once that thing has been touched. Null until then.
 */
data class HiddenFindDomain(
    val find: FindDomain,
    val behind: Int,
    val shelf: Int? = null,
    val taken: Boolean = false,
)
