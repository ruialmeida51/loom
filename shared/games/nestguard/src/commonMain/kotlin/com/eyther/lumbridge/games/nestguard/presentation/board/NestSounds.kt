package com.eyther.lumbridge.games.nestguard.presentation.board

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.nestguard.domain.battle.NestEffect
import com.eyther.lumbridge.games.nestguard.domain.model.FoeKindDomain

private const val BACKGROUND = 0.12f
private const val NEARBY = 0.35f

/** The noise of what just happened. This game is left running, so most of it is quiet. */
internal fun GameSounds.hear(effect: NestEffect) = when (effect) {
    is NestEffect.Spine -> play(sound = GameSoundDomain.TAP, volume = BACKGROUND)
    is NestEffect.Steam, is NestEffect.Sweep ->
        play(sound = GameSoundDomain.SWISH, volume = BACKGROUND)
    is NestEffect.Beam -> Unit
    is NestEffect.FoeBeaten -> if (effect.kind == FoeKindDomain.BOSS) {
        play(GameSoundDomain.WIN)
    } else {
        play(sound = GameSoundDomain.POP, volume = BACKGROUND)
    }
    is NestEffect.LevelUp -> play(sound = GameSoundDomain.LEVEL_UP, volume = NEARBY)
    is NestEffect.BigMove -> play(GameSoundDomain.THUMP)
}
