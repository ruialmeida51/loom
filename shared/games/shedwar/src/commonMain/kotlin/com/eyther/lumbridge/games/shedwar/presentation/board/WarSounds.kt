package com.eyther.lumbridge.games.shedwar.presentation.board

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedNews
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain

private const val CROWD = 0.22f
private const val NEARBY = 0.4f

/** The noise of what just happened. There is a lot of it at once, so most of it is quiet. */
internal fun GameSounds.hear(news: ShedNews) = when (news) {
    is ShedNews.CameOut -> play(sound = GameSoundDomain.PICK_UP, volume = NEARBY)
    is ShedNews.Swung -> if (news.fighter.kind.role == RoleDomain.FAR) {
        play(sound = GameSoundDomain.SWISH, volume = CROWD)
    } else {
        play(sound = GameSoundDomain.TAP, volume = CROWD)
    }
    is ShedNews.Struck -> play(sound = GameSoundDomain.THUMP, volume = CROWD)
    is ShedNews.Fell -> if (news.fighter.side == SideDomain.NEIGHBOUR) {
        play(sound = GameSoundDomain.COIN, volume = NEARBY)
    } else {
        play(sound = GameSoundDomain.POP, volume = NEARBY)
    }
    is ShedNews.TurretShot, is ShedNews.TakenAway ->
        play(sound = GameSoundDomain.SWISH, volume = CROWD)
    // Only what hits your own shed can be felt.
    is ShedNews.ShedStruck -> if (news.side == SideDomain.YOU) {
        play(GameSoundDomain.THUMP)
    } else {
        play(sound = GameSoundDomain.THUMP, volume = NEARBY)
    }
    is ShedNews.AgedUp -> play(
        if (news.side == SideDomain.YOU) GameSoundDomain.LEVEL_UP else GameSoundDomain.REFUSE,
    )
    is ShedNews.Unleashed -> play(GameSoundDomain.ROAR)
}
