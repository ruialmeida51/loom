package com.eyther.lumbridge.games.nestguard.presentation.board

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.nestguard.domain.battle.NestEffect
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain

private const val BACKGROUND = 0.1f
private const val NEARBY = 0.35f

/** The noise of what just happened. What never stops is quiet, and what the player does is not. */
internal fun GameSounds.hear(effect: NestEffect) {
    when (effect) {
        is NestEffect.Spine -> play(
            sound = if (effect.big) GameSoundDomain.THUMP else GameSoundDomain.TAP,
            volume = if (effect.big) NEARBY else BACKGROUND,
        )
        is NestEffect.Steam, is NestEffect.Sweep ->
            play(sound = GameSoundDomain.SWISH, volume = BACKGROUND)
        is NestEffect.Beaten -> if (effect.dust.boss) {
            play(GameSoundDomain.WIN)
        } else {
            play(sound = GameSoundDomain.POP, volume = BACKGROUND * 1.6f)
        }
        is NestEffect.GotIn -> play(GameSoundDomain.OUCH)
        is NestEffect.Built -> play(GameSoundDomain.PUT_DOWN)
        is NestEffect.Better -> play(
            if (effect.way == null) GameSoundDomain.LEVEL_UP else GameSoundDomain.SPARKLE,
        )
        is NestEffect.Sold -> play(GameSoundDomain.COIN)
        is NestEffect.WaveCame ->
            play(if (effect.early > 0) GameSoundDomain.COIN else GameSoundDomain.CHIME)
        is NestEffect.Met -> if (effect.dust.boss) play(GameSoundDomain.ROAR)
        is NestEffect.BossTrick -> play(sound = GameSoundDomain.ROAR, volume = NEARBY)
        is NestEffect.Cast -> play(
            when (effect.power) {
                PowerDomain.STEAM -> GameSoundDomain.CRASH
                PowerDomain.SCARE -> GameSoundDomain.JUMP
                PowerDomain.HONEY -> GameSoundDomain.LAND
            },
        )
        is NestEffect.Woken -> play(GameSoundDomain.PICK_UP)
        is NestEffect.DoorstopBroke -> play(sound = GameSoundDomain.THUMP, volume = NEARBY)
        is NestEffect.Beam, is NestEffect.Hit, is NestEffect.Patched -> Unit
    }
}
