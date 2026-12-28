package com.eyther.lumbridge.games.catrunner.presentation.board

import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds

private const val FOOTSTEP = 0.35f
private const val NIBBLE = 0.45f
private const val HALF = 0.5f
private const val HARD_LANDING = 60f

/**
 * The noise of what just happened.
 *
 * @param trail how many fish in a row, which climb a scale of their own.
 */
internal fun GameSounds.hear(news: EscapeNewsDomain, trail: Int) = when (news) {
    EscapeNewsDomain.Grabbed -> play(GameSoundDomain.MEOW)
    EscapeNewsDomain.Jumped -> play(sound = GameSoundDomain.JUMP, volume = HALF)
    EscapeNewsDomain.Leapt,
    EscapeNewsDomain.Dashed,
    EscapeNewsDomain.SlamBegan,
    EscapeNewsDomain.Slid,
    EscapeNewsDomain.Fell,
    -> play(sound = GameSoundDomain.SWISH, volume = HALF)
    EscapeNewsDomain.Climbed -> play(sound = GameSoundDomain.SWISH, volume = FOOTSTEP)
    is EscapeNewsDomain.Landed -> when {
        news.slammed -> play(sound = GameSoundDomain.THUMP, volume = HALF)
        news.speed > HARD_LANDING -> play(sound = GameSoundDomain.LAND, volume = FOOTSTEP)
        else -> Unit
    }
    is EscapeNewsDomain.ThrownUp -> play(sound = GameSoundDomain.POP, step = 2)
    is EscapeNewsDomain.FishCaught ->
        play(sound = GameSoundDomain.COIN, step = trail - 1, volume = NIBBLE)
    is EscapeNewsDomain.SecretFound -> play(GameSoundDomain.CHIME)
    is EscapeNewsDomain.PowerTaken -> play(GameSoundDomain.SPARKLE)
    is EscapeNewsDomain.WentThrough,
    is EscapeNewsDomain.Smashed,
    -> play(sound = GameSoundDomain.CRASH, volume = HALF)
    is EscapeNewsDomain.PigeonLandedOn -> play(sound = GameSoundDomain.POP, step = 1)
    is EscapeNewsDomain.LanternLit -> play(sound = GameSoundDomain.SPARKLE, volume = NIBBLE)
    is EscapeNewsDomain.BubbleBurst -> play(sound = GameSoundDomain.POP, step = 0)
    is EscapeNewsDomain.Bumped,
    EscapeNewsDomain.Caught,
    -> play(GameSoundDomain.OUCH)
    EscapeNewsDomain.JumpedHome -> play(GameSoundDomain.MEOW)
    is EscapeNewsDomain.PigeonLeft,
    EscapeNewsDomain.PowerEnded,
    EscapeNewsDomain.StartedAgain,
    EscapeNewsDomain.CameHome,
    -> Unit
}
