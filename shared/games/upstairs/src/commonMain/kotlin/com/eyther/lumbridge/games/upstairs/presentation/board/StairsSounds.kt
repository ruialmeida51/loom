package com.eyther.lumbridge.games.upstairs.presentation.board

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.upstairs.domain.model.CountSourceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountStepDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance

private const val HIGHEST = 7

/** The noise of one step of a hand. It climbs until the hand is counted. */
internal fun GameSounds.hear(step: CountStepDomain, part: Float) {
    val high = (part * HIGHEST).toInt()
    when {
        step.gain.times > WHOLE -> play(sound = GameSoundDomain.CRASH, step = high)
        step.gain.buttons > 0 -> play(sound = GameSoundDomain.COIN, step = high)
        step.source is CountSourceDomain.Hand -> play(GameSoundDomain.THUMP)
        step.source is CountSourceDomain.Charm -> play(GameSoundDomain.CHIME, step = high)
        step.source is CountSourceDomain.Rule -> play(GameSoundDomain.REFUSE)
        else -> play(sound = GameSoundDomain.POP, step = high)
    }
}

/** The noise of the score. @param share how much of what was left it takes. */
internal fun GameSounds.hearTotal(counting: CountingGlance, share: Float) = when {
    counting.isBeaten -> play(GameSoundDomain.LEVEL_UP)
    counting.isRefused -> play(GameSoundDomain.REFUSE)
    share > 0.3f -> play(GameSoundDomain.SPARKLE)
    else -> play(GameSoundDomain.THUMP)
}

/** The noise of a page opening. */
internal fun GameSounds.hear(page: StairsPageDomain) = when (page) {
    is StairsPageDomain.Choosing -> play(GameSoundDomain.THUMP)
    is StairsPageDomain.Parcel -> play(GameSoundDomain.SPARKLE)
    is StairsPageDomain.Playing -> play(GameSoundDomain.SWISH)
    is StairsPageDomain.Paid -> play(GameSoundDomain.SPARKLE)
    is StairsPageDomain.Shop -> play(GameSoundDomain.CHIME)
    is StairsPageDomain.TopOfTheStairs -> play(GameSoundDomain.WIN)
    is StairsPageDomain.Over -> play(GameSoundDomain.LOSE)
}
