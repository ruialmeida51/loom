package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * Used once and then gone. What each does is in the treat catalogue.
 *
 * @param isGhostly a note from beyond. It asks more, gives more, and only comes in parcels.
 */
enum class TreatDomain(val isGhostly: Boolean = false) {
    CARBON_PAPER,
    PEDAL_BIN,
    CACTUS_JUICE,
    COLD_TEA,
    LAMP_OIL,
    FLOOR_WAX,
    YEAST,
    HAND_MIRROR,
    STARCH,
    HOT_SAUCE,
    NEEDLE_AND_THREAD,
    PORCELAIN_GLAZE,
    OUIJA_BOARD,
    GOLD_LEAF,
    WOOLLY_JUMPER,
    PIGGY_BANK,
    MYSTERY_PARCEL,
    SECOND_WIND,
    ECHO,
    PAWN_TICKET,
    GLITTER_POT,
    HAMPER,
    EVENING_CLASS,
    SEANCE(isGhostly = true),
    GOLD_WAX(isGhostly = true),
    RED_WAX(isGhostly = true),
    BLUE_WAX(isGhostly = true),
    PURPLE_WAX(isGhostly = true),
    GOOD_VARNISH(isGhostly = true),
    POSSESSION(isGhostly = true),
    FADING_PHOTO(isGhostly = true),
    BONFIRE(isGhostly = true),
    MASQUERADE(isGhostly = true),
    FAMILY_REUNION(isGhostly = true),
    MATCHING_COATS(isGhostly = true),
    LAST_WILL(isGhostly = true),
    PENTHOUSE_KEY(isGhostly = true),
    LONG_NIGHT(isGhostly = true),
}
