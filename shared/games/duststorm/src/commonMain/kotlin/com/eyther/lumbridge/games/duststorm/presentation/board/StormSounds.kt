package com.eyther.lumbridge.games.duststorm.presentation.board

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.duststorm.domain.night.StormEffect
import com.eyther.lumbridge.games.duststorm.domain.night.StormNews
import com.eyther.lumbridge.games.duststorm.domain.night.StormPage

private const val CROWD = 0.14f
private const val LUCKY = 0.3f
private const val NEARBY = 0.35f
private const val FELT = 0.5f

/** The noise of what just happened. There is a lot of it at once, so most of it is quiet. */
internal fun GameSounds.hear(effect: StormEffect) = when (effect) {
    is StormEffect.Hit -> play(
        sound = GameSoundDomain.TAP,
        volume = if (effect.lucky) LUCKY else CROWD,
    )
    is StormEffect.Gone -> if (effect.boss) {
        play(GameSoundDomain.CRASH)
    } else {
        play(sound = GameSoundDomain.POP, volume = CROWD)
    }
    is StormEffect.Healed -> play(sound = GameSoundDomain.CHIME, volume = NEARBY)
    is StormEffect.FoundButton -> play(sound = GameSoundDomain.COIN, volume = NEARBY)
    is StormEffect.Ouch -> play(sound = GameSoundDomain.OUCH, volume = FELT)
    is StormEffect.Whoosh -> play(GameSoundDomain.SWISH)
}

/** The noise of a page opening over the night. */
internal fun GameSounds.hear(page: StormPage) = when (page) {
    is StormPage.Walking -> Unit
    is StormPage.Level -> play(GameSoundDomain.LEVEL_UP)
    is StormPage.Chest -> play(GameSoundDomain.SPARKLE)
    is StormPage.Dawn -> play(GameSoundDomain.WIN)
    is StormPage.Over -> play(GameSoundDomain.LOSE)
}

internal fun GameSounds.hear(news: StormNews) {
    if (news is StormNews.BossAwake) play(GameSoundDomain.ROAR)
}
