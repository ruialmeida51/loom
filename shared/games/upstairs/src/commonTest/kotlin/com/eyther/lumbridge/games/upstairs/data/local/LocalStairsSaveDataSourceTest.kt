package com.eyther.lumbridge.games.upstairs.data.local

import com.eyther.lumbridge.games.upstairs.data.fixtures.GameSaveFixture
import com.eyther.lumbridge.games.upstairs.domain.StairsBot
import com.eyther.lumbridge.games.upstairs.domain.StairsBot.Skill
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.newClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.shop
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsHintDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class LocalStairsSaveDataSourceTest {

    private val saves = GameSaveFixture()
    private val dataSource = LocalStairsSaveDataSource(gameSaveDataSource = saves)

    // Left and taken up again after every single thing that is done, it goes the same way.
    @Test
    fun aClimbGoesOnExactlyWhereItWas() = runTest {
        val day = LocalDate(year = 2026, month = 12, day = 24)
        for (hero in HeroDomain.entries) {
            val start = newClimb(
                hero = hero,
                seed = 31,
                locked = setOf(CharmDomain.MOON),
                trouble = TroubleDomain.RENT,
                day = day,
            )
            val straight = StairsClimb(record = StairsRecordDomain(), climb = start)
            var broken = StairsClimb(record = StairsRecordDomain(), climb = start)
            var things = 0
            while (straight.climb.page !is StairsPageDomain.Over && things < 90) {
                StairsBot(stairs = straight, skill = Skill.CARELESS).playOne()
                StairsBot(stairs = broken, skill = Skill.CARELESS).playOne()
                val save = StairsSaveDomain(record = broken.record, climb = broken.climb)
                if (broken.climb.page !is StairsPageDomain.Over) {
                    dataSource.save(save)
                    assertEquals(save, dataSource.getSave())
                    broken = StairsClimb(record = save.record, climb = save.climb ?: start)
                }
                assertEquals(straight.climb, broken.climb)
                things++
            }
        }
    }

    @Test
    fun whatIsSetOnTheMenuIsKept() = runTest {
        val save = StairsSaveDomain(
            record = StairsRecordDomain(
                hero = HeroDomain.WICK,
                unlocked = setOf(UnlockDomain.WICK),
                hints = setOf(StairsHintDomain.PICK),
                bySuit = true,
                quick = true,
            ),
        )

        dataSource.save(save)

        assertEquals(save, dataSource.getSave())
    }

    @Test
    fun aBrokenSaveStartsOver() = runTest {
        for (broken in listOf("not a save", """{"todaysDate":"someday"}""")) {
            saves.kept["up-the-stairs"] = broken

            assertNull(dataSource.getSave())
        }
    }

    // Before the house had cards to play poker with, it had fights, rooms and foes.
    @Test
    fun aSaveFromTheOldHouseKeepsItsHeroesAndNothingElse() = runTest {
        saves.kept["up-the-stairs"] = """{"hero":"WICK","unlocked":["PIP","WICK","PAPER_CLIP"],
            "best":21,"beaten":18,"bosses":3,"highestMultiplier":7,"hardestHit":212,
            "keepsakesFound":9,"wins":2,"creaks":2,"climb":{"hero":"MOSS","seed":5,"life":41,
            "mostLife":70,"deck":[{"card":"POKE","sharp":true}],"rooms":[["PLAIN","TEA"]],
            "path":[1,1],"keepsakes":["ARCADE_TOKEN"],"buttons":140,"stairs":2}}"""

        val save = assertNotNull(dataSource.getSave())

        assertEquals(
            StairsRecordDomain(
                hero = HeroDomain.WICK,
                unlocked = setOf(UnlockDomain.PIP, UnlockDomain.WICK),
            ),
            save.record,
        )
        assertNull(save.climb)
    }

    @Test
    fun aClimbWithACardNobodyKnowsIsLeftOutAndTheRecordsAreKept() = runTest {
        val climb = newClimb(hero = HeroDomain.MOSS, seed = 1)
        dataSource.save(StairsSaveDomain(record = StairsRecordDomain(best = 9), climb = climb))
        val known = saves.kept.getValue("up-the-stairs")
        saves.kept["up-the-stairs"] = known.replaceFirst("KING", "BISHOP")

        val save = dataSource.getSave()

        assertEquals(9, save?.record?.best)
        assertNull(save?.climb)
    }

    @Test
    fun howMuchTroubleWasBeatenIsKept() = runTest {
        val save = StairsSaveDomain(
            record = StairsRecordDomain(
                trouble = TroubleDomain.STEEP,
                tops = mapOf(HeroDomain.MOSS to TroubleDomain.STICKY),
            ),
        )
        dataSource.save(save)
        assertEquals(save, dataSource.getSave())
    }

    // As the version before parcels, alterations and trouble left it.
    @Test
    fun aClimbFromBeforeTheParcelsGoesOn() = runTest {
        saves.kept["up-the-stairs"] = """{"hero":"MOSS","unlocked":["PIP"],"highestStair":4,
            "goals":{"CLIMBS":1},"hints":["PICK"],"climbNow":{"hero":"MOSS","seed":5,"luck":5,
            "deck":[{"id":0,"rank":"SEVEN","suit":"MOSS","trim":"SPICED"},
            {"id":1,"rank":"KING","suit":"BRAM"}],"firstDeck":52,"stair":4,"climbed":3,
            "score":"120","hands":2,"swaps":1,"hand":[0,1],"pile":[],
            "charms":[{"charm":"HONEY","grown":3}],"treats":["STARCH"],"buttons":6,
            "levels":{"PAIR":2},"played":{"PAIR":3},"playedHere":["PAIR"],"napping":[],
            "locked":[],"swappedAway":4,"sneaks":0,"bestHand":"300","endless":false,
            "shop":{"charms":["ROCKET"],"treats":[],"lessons":["PAIR"],"looks":1}}}"""
        val climb = assertNotNull(assertNotNull(dataSource.getSave()).climb)
        assertEquals(listOf(OwnedCharmDomain(CharmDomain.HONEY, grown = 3)), climb.charms)
        assertEquals(listOf(CharmOfferDomain(CharmDomain.ROCKET)), climb.shop?.charms)
        assertEquals(TroubleDomain.NONE, climb.trouble)
    }
}
