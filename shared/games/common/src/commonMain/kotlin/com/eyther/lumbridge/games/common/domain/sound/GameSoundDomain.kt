package com.eyther.lumbridge.games.common.domain.sound

/**
 * The noises the games share. Each is a file of the same name in `files/sounds`.
 *
 * @param climbs it goes up a scale when it is heard again and again.
 * @param buzz what a hand feels with it, for what matters and does not come in crowds.
 * @param ends a tune of its own, which the music waits for.
 */
enum class GameSoundDomain(
    val climbs: Boolean = false,
    val buzz: GameBuzzDomain? = null,
    val ends: Boolean = false,
) {
    TAP,
    PICK_UP(climbs = true, buzz = GameBuzzDomain.LIGHT),
    PUT_DOWN(buzz = GameBuzzDomain.LIGHT),
    POP(climbs = true),
    CHIME(climbs = true, buzz = GameBuzzDomain.LIGHT),
    COIN(climbs = true),
    SWISH,
    THUMP(buzz = GameBuzzDomain.STRONG),
    CRASH(climbs = true, buzz = GameBuzzDomain.STRONG),
    REFUSE(buzz = GameBuzzDomain.BAD),
    OUCH(buzz = GameBuzzDomain.STRONG),
    JUMP,
    LAND,
    SPARKLE(buzz = GameBuzzDomain.LIGHT),
    LEVEL_UP(buzz = GameBuzzDomain.GOOD),
    ROAR(buzz = GameBuzzDomain.STRONG),
    MEOW,
    WIN(buzz = GameBuzzDomain.GOOD, ends = true),
    LOSE(buzz = GameBuzzDomain.BAD, ends = true),
}
