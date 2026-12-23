package com.eyther.lumbridge.games.shedwar.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedBattle
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedOrders
import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import com.eyther.lumbridge.games.shedwar.domain.model.StreetDomain
import com.eyther.lumbridge.games.shedwar.domain.model.WarDomain
import com.eyther.lumbridge.games.shedwar.domain.usecase.FinishWarUseCase
import com.eyther.lumbridge.games.shedwar.domain.usecase.StartWarUseCase
import kotlin.test.Test
import kotlin.test.assertTrue

private const val WARS = 60
private const val FRAME = 1 / 10f
private const val MINUTE = 60f
private const val TOO_LONG = 1_200f

/** Lets two shed owners fight it out many times and checks that it stays a fair and short fight. */
class ShedWarBalanceTest {

    // Somebody who looks at the screen, but is no champion.
    private val sensible = PlanTuning(pay = 1f, thinks = 1.3f, care = 0.75f)

    // Somebody who taps whatever is lit.
    private val careless = PlanTuning(pay = 1f, thinks = 1.8f, care = 0.2f)

    @Test
    fun theFirstSettingIsEasyAndTheLastOneIsNot() {
        val squabble = play(war = WarDomain.NextDoor(FeudDomain.SQUABBLE), player = sensible)
        val feud = play(war = WarDomain.NextDoor(FeudDomain.FEUD), player = sensible)
        val war = play(war = WarDomain.NextDoor(FeudDomain.WAR), player = sensible)
        val tapping = play(war = WarDomain.NextDoor(FeudDomain.SQUABBLE), player = careless)
        println("squabble $squabble\nfeud $feud\nwar $war\ntapping $tapping")

        assertTrue(squabble.wins in 0.8f..1f)
        assertTrue(feud.wins in 0.45f..0.8f)
        assertTrue(war.wins in 0.1f..0.4f)
        assertTrue(tapping.wins in 0.5f..0.9f)
        for (outcome in listOf(squabble, feud, war, tapping)) {
            assertTrue(outcome.minutes in 3f..10f)
            assertTrue(outcome.longest < TOO_LONG / MINUTE)
        }
    }

    @Test
    fun theStreetEndsSomewhereButNotAtTheFirstDoor() {
        val reached = (0 until WARS / 2).map { streetReached(seed = it) }.sorted()
        println("street $reached")

        assertTrue(reached[reached.size / 2] in 2..8)
    }

    private fun play(war: WarDomain, player: PlanTuning): Outcome {
        val battles = (0 until WARS).map { fight(war = war, player = player, seed = it) }
        return Outcome(
            wins = battles.count { it.loser == SideDomain.NEIGHBOUR } / WARS.toFloat(),
            minutes = battles.map { it.seconds }.average().toFloat() / MINUTE,
            middle = battles.map { it.seconds }.sorted()[WARS / 2] / MINUTE,
            longest = battles.maxOf { it.seconds } / MINUTE,
            age = battles.map { it.you.age.ordinal + 1 }.average().toFloat(),
        )
    }

    private fun fight(war: WarDomain, player: PlanTuning, seed: Int): ShedBattle {
        val battle = StartWarUseCase().start(war = war, seed = seed)
        val you = ShedOrders(side = SideDomain.YOU, plan = player, dice = Dice(seed = seed + 9_000))
        while (battle.loser == null && battle.seconds < TOO_LONG) {
            you.tick(battle = battle, seconds = FRAME)
            battle.advance(FRAME)
            battle.takeNews()
        }
        return battle
    }

    private fun streetReached(seed: Int): Int {
        var record = ShedRecordDomain()
        var street: StreetDomain? = StreetDomain(coins = ShedTuning.FIRST_COINS)
        while (street != null) {
            val war = WarDomain.Street(street)
            val battle = fight(war = war, player = sensible, seed = seed * 100 + street.number)
            record = FinishWarUseCase()(record = record, war = war, battle = battle)
            street = record.street
        }
        return record.bestStreet
    }

    private data class Outcome(
        val wins: Float,
        val minutes: Float,
        val middle: Float,
        val longest: Float,
        val age: Float,
    )
}
