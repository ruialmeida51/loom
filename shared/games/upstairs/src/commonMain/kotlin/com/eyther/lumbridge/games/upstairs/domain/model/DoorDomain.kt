package com.eyther.lumbridge.games.upstairs.domain.model

/** What waits behind a door. */
enum class DoorDomain(val fights: Boolean = false) {
    PLAIN(fights = true),
    BREATHING(fights = true),
    TEA,
    COFFIN,
    WORKBENCH,
    SWAP_TABLE,
    AJAR,
    BOSS(fights = true),
}
