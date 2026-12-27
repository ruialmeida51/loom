package com.eyther.lumbridge.games.catrunner.presentation.board

import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds

private const val FOOTSTEP = 0.35f
private const val NIBBLE = 0.45f

/**
 * The noise of what just happened.
 *
 * @param combo how many things in a row, this one included.
 * @param trail how many fish in a row, which climb a scale of their own.
 */
internal fun GameSounds.hear(news: RunNewsDomain, combo: Int, trail: Int) = when (news) {
    is RunNewsDomain.JumpedAgain -> play(GameSoundDomain.JUMP)
    is RunNewsDomain.Landed -> play(sound = GameSoundDomain.LAND, volume = FOOTSTEP)
    is RunNewsDomain.Bounced -> play(sound = GameSoundDomain.POP, step = 2)
    is RunNewsDomain.FishCaught -> if (news.worth > 1) {
        play(GameSoundDomain.SPARKLE)
    } else {
        play(sound = GameSoundDomain.COIN, step = trail - 1, volume = NIBBLE)
    }
    is RunNewsDomain.Smashed -> play(sound = GameSoundDomain.CRASH, step = combo - 1)
    is RunNewsDomain.PigeonLandedOn -> play(sound = GameSoundDomain.POP, step = combo - 1)
    is RunNewsDomain.PigeonLeft -> play(sound = GameSoundDomain.SWISH, volume = NIBBLE)
    is RunNewsDomain.CloseShave -> play(GameSoundDomain.SWISH)
    is RunNewsDomain.ShieldBurst -> play(sound = GameSoundDomain.POP, step = 0)
    is RunNewsDomain.Hurt -> play(GameSoundDomain.OUCH)
    is RunNewsDomain.PowerTaken -> play(
        when (news.power) {
            PowerDomain.DASH -> GameSoundDomain.MEOW
            else -> GameSoundDomain.LEVEL_UP
        },
    )
    is RunNewsDomain.ChaseBegan -> play(GameSoundDomain.ROAR)
    is RunNewsDomain.GotAway -> play(GameSoundDomain.WIN)
    is RunNewsDomain.MissionDone -> play(GameSoundDomain.SPARKLE)
    is RunNewsDomain.ComboEnded -> Unit
}
