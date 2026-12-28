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

// A combo goes up a note for this many.
private const val COMBO_NOTE = 10

/** The noise of what just happened. There is a lot of it at once, so most of it is quiet. */
internal fun GameSounds.hear(effect: StormEffect, combo: Int) = when (effect) {
    is StormEffect.Hit -> play(
        sound = GameSoundDomain.TAP,
        volume = if (effect.lucky) LUCKY else CROWD,
    )
    is StormEffect.Gone -> when {
        effect.foe.boss != null -> play(GameSoundDomain.CRASH)
        effect.foe.crowned -> play(sound = GameSoundDomain.THUMP, volume = FELT)
        else -> play(sound = GameSoundDomain.POP, step = combo / COMBO_NOTE, volume = CROWD)
    }
    is StormEffect.Healed -> play(sound = GameSoundDomain.CHIME, volume = NEARBY)
    is StormEffect.FoundButtons -> play(sound = GameSoundDomain.COIN, volume = NEARBY)
    is StormEffect.Ouch -> play(sound = GameSoundDomain.OUCH, volume = FELT)
    is StormEffect.Whoosh -> play(GameSoundDomain.SWISH)
    is StormEffect.Broke -> play(sound = GameSoundDomain.THUMP, volume = FELT)
    is StormEffect.Cushioned -> play(sound = GameSoundDomain.PUT_DOWN, volume = FELT)
    is StormEffect.Rang -> play(sound = GameSoundDomain.CHIME, volume = FELT)
}

/** The noise of a page opening over the night. */
internal fun GameSounds.hear(page: StormPage) = when (page) {
    is StormPage.Walking -> Unit
    is StormPage.Idea -> play(GameSoundDomain.SPARKLE)
    is StormPage.Level -> play(GameSoundDomain.LEVEL_UP)
    is StormPage.Chest -> play(GameSoundDomain.SPARKLE)
    is StormPage.Dawn -> play(GameSoundDomain.WIN)
    is StormPage.Over -> play(GameSoundDomain.LOSE)
}

internal fun GameSounds.hear(news: StormNews) {
    when (news) {
        is StormNews.BossAwake -> play(GameSoundDomain.ROAR)
        is StormNews.Stampede, is StormNews.Ring -> play(GameSoundDomain.REFUSE)
        else -> Unit
    }
}
