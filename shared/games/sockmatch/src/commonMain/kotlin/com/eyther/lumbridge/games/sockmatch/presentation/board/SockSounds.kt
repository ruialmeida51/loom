package com.eyther.lumbridge.games.sockmatch.presentation.board

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain

// Climbs this often and starts again, so that it never stays at the top.
private const val CLIMBS = 5

/** The noise of what just happened. A set is heard when it has flown together, not before. */
internal fun GameSounds.hear(news: SockNewsDomain) = when (news) {
    is SockNewsDomain.Folded -> Unit
    is SockNewsDomain.Tumbled -> play(GameSoundDomain.SWISH)
    is SockNewsDomain.Loaded -> play(GameSoundDomain.THUMP)
    is SockNewsDomain.Chaired -> play(GameSoundDomain.PUT_DOWN)
    is SockNewsDomain.Named -> play(GameSoundDomain.LEVEL_UP)
    is SockNewsDomain.HelperFound -> play(GameSoundDomain.SPARKLE)
    is SockNewsDomain.CatLeft -> play(GameSoundDomain.MEOW)
    is SockNewsDomain.RareFound -> play(GameSoundDomain.LEVEL_UP)
    is SockNewsDomain.Thawed -> play(GameSoundDomain.SPARKLE)
    is SockNewsDomain.LineFell -> play(GameSoundDomain.THUMP)
}

/**
 * @param neatInARow how many neat sets in a row, this one included.
 * @param finished nothing is left to fold. Only that earns the long tune.
 */
internal fun GameSounds.hear(
    fold: SockNewsDomain.Folded,
    neatInARow: Int,
    finished: Boolean,
) = when {
    finished -> play(GameSoundDomain.WIN)
    fold.gold -> play(GameSoundDomain.LEVEL_UP)
    neatInARow > 0 -> play(sound = GameSoundDomain.CHIME, step = (neatInARow - 1) % CLIMBS)
    else -> play(GameSoundDomain.PUT_DOWN)
}
