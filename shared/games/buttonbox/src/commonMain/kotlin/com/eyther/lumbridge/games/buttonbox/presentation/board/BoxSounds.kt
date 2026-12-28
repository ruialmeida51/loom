package com.eyther.lumbridge.games.buttonbox.presentation.board

import com.eyther.lumbridge.games.buttonbox.domain.play.BoxStep
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds

private const val SOFTLY = 0.35f

/** The noise of what the board is about to show. */
internal fun GameSounds.hear(step: BoxStep) = when (step) {
    is BoxStep.Swapped -> play(sound = GameSoundDomain.SWISH, volume = SOFTLY)
    is BoxStep.Refused -> play(GameSoundDomain.REFUSE)
    is BoxStep.Cleared -> play(
        sound = if (step.blasts.isEmpty()) GameSoundDomain.POP else GameSoundDomain.CRASH,
        step = step.chain - 1,
    )
    is BoxStep.KeysOut -> play(GameSoundDomain.SPARKLE)
    is BoxStep.JarFilled -> play(GameSoundDomain.SPARKLE)
    is BoxStep.BossMoved -> play(sound = GameSoundDomain.SWISH, volume = SOFTLY)
    is BoxStep.Shaken -> play(GameSoundDomain.THUMP)
    is BoxStep.Fell, is BoxStep.Fluttered -> Unit
}
