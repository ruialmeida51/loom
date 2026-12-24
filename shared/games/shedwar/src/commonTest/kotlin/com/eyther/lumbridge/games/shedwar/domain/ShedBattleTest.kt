package com.eyther.lumbridge.games.shedwar.domain

import com.eyther.lumbridge.games.shedwar.domain.battle.ShedNews
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedSide
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.domain.model.FighterDomain
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShelfDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import com.eyther.lumbridge.games.shedwar.domain.model.StreetDomain
import com.eyther.lumbridge.games.shedwar.domain.model.WarDomain
import com.eyther.lumbridge.games.shedwar.domain.usecase.FinishWarUseCase
import com.eyther.lumbridge.games.shedwar.domain.usecase.StartWarUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ShedBattleTest {

    private val nextDoor = WarDomain.NextDoor(FeudDomain.SQUABBLE)

    @Test
    fun whoeverIsSentIsPaidForAndComesOutLater() {
        val battle = StartWarUseCase().start(war = nextDoor, seed = 1)
        val coins = battle.you.coins

        assertTrue(battle.onSent(RoleDomain.QUICK))
        assertEquals(coins - battle.you.cost(RoleDomain.QUICK), battle.you.coins)
        assertTrue(battle.you.fighters.isEmpty())
        battle.advance(ShedTuning.Quick.training + 0.1f)

        assertEquals(FighterDomain.DAMP_NEWT, battle.you.fighters.single().kind)
        assertTrue(battle.takeNews().any { it is ShedNews.CameOut })
    }

    @Test
    fun nothingIsBoughtOnCredit() {
        val battle = StartWarUseCase().start(war = nextDoor, seed = 1)

        assertFalse(battle.onSent(RoleDomain.BIG))
        assertFalse(battle.onShelfBought())
        assertFalse(battle.onAgedUp())
        assertFalse(battle.onUnleashed())
        assertEquals(ShedTuning.FIRST_COINS, battle.you.coins)
    }

    @Test
    fun nobodyWalksThroughAFriend() {
        val battle = StartWarUseCase().start(war = nextDoor, seed = 1)
        repeat(4) { battle.onSent(RoleDomain.QUICK) }
        repeat(80) {
            battle.advance(0.1f)
            val places = battle.you.fighters.map { it.at }
            assertEquals(places.sortedDescending(), places)
        }
    }

    @Test
    fun twoWhoMeetCanAlwaysReachEachOther() {
        for (role in RoleDomain.entries) {
            assertTrue(ShedTuning.role(role).range > ShedTuning.GAP)
        }
    }

    @Test
    fun theShelfTakesTheNewestTurretInsteadOfTheOldest() {
        val start = StreetDomain(
            age = AgeDomain.HAUNT,
            coins = 10_000,
            turrets = listOf(AgeDomain.HAUNT, AgeDomain.STONE),
            places = 2,
        )
        val you = ShedSide(side = SideDomain.YOU, start = start)

        assertTrue(you.buyForShelf())
        assertEquals(listOf(AgeDomain.HAUNT, AgeDomain.HAUNT), you.turrets.map { it.age })
        assertTrue(you.nextForShelf() is ShelfDomain.Place)
        assertTrue(you.buyForShelf())
        assertTrue(you.buyForShelf())
        assertEquals(ShelfDomain.Full, you.nextForShelf())
    }

    @Test
    fun aNewAgeKeepsWhatWasBroken() {
        val start = StreetDomain(experience = 5_000, lifePart = 0.5f)
        val you = ShedSide(side = SideDomain.YOU, start = start)
        val missing = you.mostLife - you.life

        assertTrue(you.ageUp())
        assertEquals(AgeDomain.HAUNT, you.age)
        assertEquals(missing, you.mostLife - you.life, absoluteTolerance = 0.5f)
    }

    @Test
    fun theStreetGoesOnFromWhatIsLeft() {
        val street = StreetDomain(number = 3, age = AgeDomain.PAWS, coins = 200, places = 2)
        val war = WarDomain.Street(street)
        val battle = StartWarUseCase().start(war = war, seed = 1)
        battle.neighbour.life = 0f
        battle.you.life = battle.you.mostLife / 2
        battle.advance(0.1f)
        val record = FinishWarUseCase()(record = ShedRecordDomain(), war = war, battle = battle)
        val next = checkNotNull(record.street)

        assertEquals(3, record.bestStreet)
        assertEquals(4, next.number)
        assertEquals(AgeDomain.PAWS, next.age)
        assertEquals(2, next.places)
        assertEquals(1f, next.lifePart)
    }
}
