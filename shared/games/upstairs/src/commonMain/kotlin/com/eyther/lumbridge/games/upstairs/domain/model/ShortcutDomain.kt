package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * What lies on the way when a stair is sneaked past.
 *
 * @param parcel opened on the spot.
 * @param waits it does nothing until its moment comes, such as the next table.
 */
enum class ShortcutDomain(
    val parcel: ParcelKindDomain? = null,
    val waits: Boolean = false,
) {
    BUTTONS,
    CHARM,
    PRACTICE,
    TREATS,
    CARD_PARCEL(parcel = ParcelKindDomain.CARDS),
    TREAT_PARCEL(parcel = ParcelKindDomain.TREATS),
    LESSON_PARCEL(parcel = ParcelKindDomain.LESSONS),
    CHARM_PARCEL(parcel = ParcelKindDomain.CHARMS),
    GHOST_PARCEL(parcel = ParcelKindDomain.GHOSTS),
    OTHER_RULE,
    QUICK_FEET,
    FREE_TABLE(waits = true),
    FREE_LOOK(waits = true),
    FINISHED_CHARM(waits = true),
    MORE_ALTERATIONS(waits = true),
    BIG_PAY(waits = true),
    MORE_CARDS(waits = true),
    TWICE(waits = true),
}
