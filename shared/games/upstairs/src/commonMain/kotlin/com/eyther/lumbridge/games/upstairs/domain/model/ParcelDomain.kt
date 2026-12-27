package com.eyther.lumbridge.games.upstairs.domain.model

/** Something wrapped. A few things are inside, and only some of them can be kept. */
data class ParcelDomain(val kind: ParcelKindDomain, val size: ParcelSizeDomain) {
    // Charms and ghost notes come in smaller numbers.
    val inside: Int
        get() = when (kind) {
            ParcelKindDomain.CHARMS, ParcelKindDomain.GHOSTS -> size.inside - 1
            else -> size.inside
        }
}
