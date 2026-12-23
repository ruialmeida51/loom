package com.eyther.lumbridge.games.sockmatch.presentation.board

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain

/** The noise of what just happened. A set is heard when it has flown together, not before. */
internal fun GameSounds.hear(news: SockNewsDomain) = when (news) {
    is SockNewsDomain.Folded -> Unit
    is SockNewsDomain.Tumbled -> play(GameSoundDomain.SWISH)
    is SockNewsDomain.Loaded -> play(GameSoundDomain.THUMP)
    is SockNewsDomain.Chaired -> play(GameSoundDomain.PUT_DOWN)
    is SockNewsDomain.Named -> play(GameSoundDomain.LEVEL_UP)
    is SockNewsDomain.HelperFound -> play(GameSoundDomain.SPARKLE)
    is SockNewsDomain.CatLeft -> play(GameSoundDomain.MEOW)
}

/** @param streak how many sets in a row, this one included. */
internal fun GameSounds.hear(fold: SockNewsDomain.Folded, streak: Int) = when {
    fold.emptied -> play(GameSoundDomain.WIN)
    fold.gold -> play(GameSoundDomain.LEVEL_UP)
    else -> play(sound = GameSoundDomain.CHIME, step = streak - 1)
}
