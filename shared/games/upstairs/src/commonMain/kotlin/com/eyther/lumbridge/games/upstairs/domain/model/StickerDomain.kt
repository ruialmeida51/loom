package com.eyther.lumbridge.games.upstairs.domain.model

/** What is wrong with a charm for sale, once there is enough trouble in the house. */
enum class StickerDomain {
    /** Can be neither sold nor destroyed. */
    STUCK,

    /** Stops working after a few stairs. */
    FADING,

    /** Costs almost nothing now, and something after every stair. */
    RENTED,
}
