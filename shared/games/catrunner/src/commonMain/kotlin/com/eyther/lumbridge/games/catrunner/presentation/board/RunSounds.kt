package com.eyther.lumbridge.games.catrunner.presentation.board

import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds

private const val FOOTSTEP = 0.35f

/**
 * The noise of what just happened.
 *
 * @param combo how many things in a row, this one included.
 */
internal fun GameSounds.hear(news: RunNewsDomain, combo: Int) = when (news) {
    is RunNewsDomain.JumpedAgain -> play(GameSoundDomain.JUMP)
    is RunNewsDomain.Landed -> play(sound = GameSoundDomain.LAND, volume = FOOTSTEP)
    is RunNewsDomain.FishCaught -> play(GameSoundDomain.COIN)
    is RunNewsDomain.Smashed -> play(sound = GameSoundDomain.CRASH, step = combo - 1)
    is RunNewsDomain.PigeonLandedOn -> play(sound = GameSoundDomain.POP, step = combo - 1)
    is RunNewsDomain.CloseShave, is RunNewsDomain.UmbrellaOpened -> play(GameSoundDomain.SWISH)
    is RunNewsDomain.Hurt -> play(GameSoundDomain.OUCH)
    is RunNewsDomain.PowerTaken -> play(GameSoundDomain.LEVEL_UP)
    is RunNewsDomain.MissionDone -> play(GameSoundDomain.SPARKLE)
    is RunNewsDomain.ComboEnded -> Unit
}
