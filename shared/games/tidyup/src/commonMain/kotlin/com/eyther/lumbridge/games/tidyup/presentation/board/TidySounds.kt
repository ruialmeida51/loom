package com.eyther.lumbridge.games.tidyup.presentation.board

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.tidyup.domain.model.TidyNewsDomain

/** The noise of what just happened. */
internal fun GameSounds.hear(news: TidyNewsDomain) = when (news) {
    is TidyNewsDomain.PutRight -> play(sound = GameSoundDomain.POP, step = news.chain - 1)
    is TidyNewsDomain.ShelfTidy -> play(GameSoundDomain.LEVEL_UP)
    is TidyNewsDomain.Found -> play(GameSoundDomain.SPARKLE)
}
