package com.eyther.lumbridge.games.upstairs.presentation.board

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.upstairs.domain.fight.FightNews
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain

private const val HARD_HIT = 60
private const val HIGH = 3

/**
 * The noise of what just happened.
 *
 * @param multiplier climbs with every card that matches, and so does the noise.
 */
internal fun GameSounds.hear(news: FightNews, multiplier: Int) = when (news) {
    is FightNews.Struck -> when {
        news.damage == 0 -> play(GameSoundDomain.TAP)
        news.damage > HARD_HIT -> play(sound = GameSoundDomain.CRASH, step = HIGH)
        else -> play(GameSoundDomain.THUMP)
    }
    is FightNews.Fell -> play(GameSoundDomain.CRASH)
    is FightNews.SweptAway, is FightNews.Burned, is FightNews.Dealt ->
        play(GameSoundDomain.SWISH)
    is FightNews.GotAngry -> play(GameSoundDomain.ROAR)
    is FightNews.Hurt ->
        play(if (news.damage == 0) GameSoundDomain.TAP else GameSoundDomain.OUCH)
    is FightNews.Blocked -> play(GameSoundDomain.PUT_DOWN)
    is FightNews.Matched -> play(sound = GameSoundDomain.CHIME, step = multiplier - 1)
    is FightNews.Played -> play(GameSoundDomain.PICK_UP)
    is FightNews.MultiplierRose -> play(GameSoundDomain.SPARKLE)
    is FightNews.Moved, is FightNews.Said -> Unit
}

/** The noise of a room opening. */
internal fun GameSounds.hear(page: StairsPageDomain) = when (page) {
    is StairsPageDomain.Reward -> play(GameSoundDomain.LEVEL_UP)
    is StairsPageDomain.Find -> play(GameSoundDomain.SPARKLE)
    is StairsPageDomain.Tea -> play(GameSoundDomain.CHIME)
    is StairsPageDomain.SwapTable -> play(GameSoundDomain.COIN)
    is StairsPageDomain.TopOfTheStairs -> play(GameSoundDomain.WIN)
    is StairsPageDomain.Over -> play(GameSoundDomain.LOSE)
    is StairsPageDomain.Doors, is StairsPageDomain.Fight, is StairsPageDomain.Odd,
    is StairsPageDomain.Workbench, is StairsPageDomain.Sharpen, is StairsPageDomain.LoseCard ->
        play(GameSoundDomain.TAP)
}
