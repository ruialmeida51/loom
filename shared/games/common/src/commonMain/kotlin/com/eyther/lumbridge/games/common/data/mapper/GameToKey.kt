package com.eyther.lumbridge.games.common.data.mapper

import com.eyther.lumbridge.games.common.domain.model.GameDomain

// What the server and the phone call each game. A name that is in use never changes,
// unless its score starts to count something else and has to begin again.
internal val GameDomain.key: String
    get() = when (this) {
        GameDomain.QUIET_COLOURS -> "quiet-colours"
        GameDomain.NEST_GUARD -> "nest-guard-waves"
        GameDomain.BUTTON_BOX -> "button-box"
        GameDomain.DUST_STORM -> "dust-storm"
        GameDomain.UP_THE_STAIRS -> "up-the-stairs-climbed"
        GameDomain.WAR_OF_THE_SHEDS -> "war-of-the-sheds"
        GameDomain.SOCK_MATCH -> "sock-match"
        GameDomain.TIDY_UP -> "tidy-up"
        GameDomain.CAT_RUNNER -> "cat-runner"
    }

/** Null for a game this version of the app does not have. */
internal fun gameOrNull(key: String): GameDomain? = GameDomain.entries.firstOrNull { it.key == key }
