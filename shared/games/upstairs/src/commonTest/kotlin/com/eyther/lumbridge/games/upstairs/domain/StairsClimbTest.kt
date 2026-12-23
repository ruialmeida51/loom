package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.newClimb
import com.eyther.lumbridge.games.upstairs.domain.fight.FightNews
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FightLineDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WareDomain
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartDailyClimbUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class StairsClimbTest {

    @Test
    fun theSameDayIsTheSameHouse() {
        val day = LocalDate(year = 2026, month = 12, day = 24)
        val first = StairsClimb(
            record = StairsRecordDomain(),
            climb = StartDailyClimbUseCase()(record = StairsRecordDomain(), day = day),
        )
        val second = StairsClimb(
            record = StairsRecordDomain(creaks = 3),
            climb = StartDailyClimbUseCase()(record = StairsRecordDomain(creaks = 3), day = day),
        )

        assertEquals(first.climb, second.climb)
        first.onDoor(lane = 1)
        second.onDoor(lane = 1)
        assertEquals(first.fight?.foes?.map { it.life }, second.fight?.foes?.map { it.life })
        assertEquals(first.fight?.cards, second.fight?.cards)
    }

    @Test
    fun leavingAFightStartsThatFightAgain() {
        val climb = newStairs()
        climb.onDoor(lane = 0)
        val cards = climb.fight?.cards
        climb.fight?.onPlayed(index = 0)

        val again = StairsClimb(record = climb.record, climb = climb.doorstep)
        again.onDoor(lane = 0)

        assertEquals(cards, again.fight?.cards)
        assertEquals(StairsTuning.LIFE, again.fight?.life)
    }

    @Test
    fun onlyDoorsNextToTheLastOneOpen() {
        val climb = newStairs().climb.copy(path = listOf(0))

        assertTrue(climb.canOpen(row = 1, lane = 0))
        assertTrue(climb.canOpen(row = 1, lane = 1))
        assertFalse(climb.canOpen(row = 1, lane = 2))
        assertFalse(climb.canOpen(row = 2, lane = 0))
    }

    @Test
    fun theSameColourTwiceRaisesTheMultiplier() {
        val deck = List(5) { HeldCardDomain(CardDomain.POKE) }
        val fight = fight(deck = deck)

        fight.onPlayed(index = 0)
        while (fight.step()) Unit
        assertEquals(1, fight.multiplier)
        val before = fight.foes.single().life
        fight.onPlayed(index = 0)
        while (fight.step()) Unit

        assertEquals(2, fight.multiplier)
        assertEquals(before - 14, fight.foes.single().life)
    }

    @Test
    fun aCardCostsSteamAndIsRefusedWithoutIt() {
        val fight = fight(deck = List(5) { HeldCardDomain(CardDomain.LID_ON) })
        repeat(StairsTuning.STEAM) { assertTrue(fight.onPlayed(index = 0)) }

        assertFalse(fight.onPlayed(index = 0))
        assertEquals(18, fight.block)
        assertTrue(FightNews.Said(FightLineDomain.OUT_OF_STEAM) in fight.takeNews())
    }

    @Test
    fun losingACardIsOnlyPaidForOnceItIsChosen() {
        val start = newStairs().climb
        val climb = StairsClimb(
            record = StairsRecordDomain(),
            climb = start.copy(
                rooms = start.rooms.map { row -> row.map { DoorDomain.SWAP_TABLE } },
                buttons = StairsTuning.LOSE_CARD_PRICE * 2,
            ),
        )
        climb.onDoor(lane = 0)
        val buttons = climb.climb.buttons
        val cards = climb.climb.deck.size
        val page = climb.page as StairsPageDomain.SwapTable
        val item = page.items.indexOfFirst { it.ware == WareDomain.LoseCard }

        climb.onBought(item)
        climb.onNeverMind()
        assertEquals(buttons, climb.climb.buttons)
        climb.onBought(item)
        climb.onCardLost(index = 0)

        assertEquals(buttons - StairsTuning.LOSE_CARD_PRICE, climb.climb.buttons)
        assertEquals(cards - 1, climb.climb.deck.size)
        assertEquals(page.items.size, (climb.page as StairsPageDomain.SwapTable).items.size)
    }

    private fun newStairs(seed: Int = 7) = StairsClimb(
        record = StairsRecordDomain(),
        climb = newClimb(hero = HeroDomain.MOSS, creaks = 0, seed = seed, day = null),
    )

    private fun fight(deck: List<HeldCardDomain>) = StairsFight(
        climb = newStairs().climb.copy(deck = deck, path = listOf(0)),
        foes = listOf(FoeDomain.HAUNTED_CABINET),
        dice = Dice(seed = 3),
    )
}
