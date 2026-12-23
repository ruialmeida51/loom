package com.eyther.lumbridge.games.nestguard.domain

import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestNewsDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TrickDomain

/**
 * Plays by itself: buys the cheapest level, takes the first of every choice and never misses one.
 *
 * @param secondTricks learns the other trick of each pair.
 */
internal class NestBot(
    var battle: NestBattle,
    private val everySeconds: Float = 3f,
    private val secondTricks: Boolean = false,
    private val attentiveSeconds: Float = Float.MAX_VALUE,
) {
    var seconds = 0f
        private set
    var losses = 0
        private set
    private var untilNext = 0f

    fun play(minutes: Int, until: (battle: NestBattle) -> Boolean = { false }) {
        val end = seconds + minutes * 60
        while (seconds < end && !until(battle)) {
            answerStory()
            battle.onFrame(FRAME)
            seconds += FRAME
            untilNext -= FRAME
            losses += battle.takeNews().count { news ->
                news is NestNewsDomain.WaveLost || news is NestNewsDomain.FloorLost
            }
            battle.takeEffects()
            if (untilNext <= 0 && seconds < attentiveSeconds) {
                untilNext = everySeconds
                improve()
            }
        }
    }

    private fun answerStory() {
        if (battle.progress.scene != null) battle.onSceneOver()
        if (battle.progress.choosingFix) {
            val fixes = HouseFixDomain.entries.filter { it.room == battle.progress.room }
            battle.onMended(if (secondTricks) fixes.last() else fixes.first())
        }
    }

    private fun improve() {
        battle.progress.offer.firstOrNull()?.let(battle::onHelper)
        do {
            val cheapest = battle.progress.team.minBy(battle.rules::levelCost)
        } while (battle.onLevelUp(cheapest))
        for (hero in battle.progress.team) {
            val pair = battle.rules.openPair(hero) ?: continue
            val tricks = TrickDomain.entries.filter { it.hero == hero && it.pair == pair }
            battle.onTrick(if (secondTricks) tricks.last() else tricks.first())
        }
        for (gear in battle.progress.found) {
            if (battle.progress.wearer(gear) != null) continue
            val hero = battle.progress.team.firstOrNull { hero ->
                gear.slot !in battle.progress.hero(hero).gear
            }
            if (hero != null) battle.onGear(hero = hero, gear = gear)
        }
    }

    private companion object {
        const val FRAME = 1f / 30
    }
}
