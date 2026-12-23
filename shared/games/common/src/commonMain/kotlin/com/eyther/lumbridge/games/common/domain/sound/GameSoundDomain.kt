package com.eyther.lumbridge.games.common.domain.sound

/**
 * The noises the games share. Each is made in code, so none of them is a file.
 *
 * @param climbs it goes up a scale when it is heard again and again.
 */
enum class GameSoundDomain(val climbs: Boolean = false) {
    TAP,
    PICK_UP(climbs = true),
    PUT_DOWN,
    POP(climbs = true),
    CHIME(climbs = true),
    COIN(climbs = true),
    SWISH,
    THUMP,
    CRASH(climbs = true),
    REFUSE,
    OUCH,
    JUMP,
    LAND,
    SPARKLE,
    LEVEL_UP,
    ROAR,
    MEOW,
    WIN,
    LOSE,
}
