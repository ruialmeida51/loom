package com.eyther.lumbridge.games.nestguard.data.local

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.nestguard.domain.model.BuiltDomain
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestRunDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class LocalNestSaveDataSourceTest {
    private val kept = mutableMapOf<String, String>()
    private val dataSource = LocalNestSaveDataSource(
        gameSaveDataSource = object : GameSaveDataSource {
            override suspend fun load(key: String): String? = kept[key]

            override suspend fun save(key: String, value: String?) {
                if (value == null) kept.remove(key) else kept[key] = value
            }
        },
    )

    @Test
    fun everythingComesBackAsItWas() = runTest {
        for (place in listOf(PlaceDomain.Level(LevelDomain.NO_BULB), PlaceDomain.Stairs)) {
            val progress = NestProgressDomain(
                stars = mapOf(LevelDomain.UNDER_THE_TABLE to 3, LevelDomain.THE_PILLOW to 1),
                upgrades = mapOf(UpgradeDomain.KETTLE to 2),
                told = setOf(StorySceneDomain.OPENING),
                met = setOf(DustDomain.BUNNY, DustDomain.SOCK),
                bestWaves = 17,
                run = NestRunDomain(
                    place = place,
                    wavesCome = 4,
                    lives = 13,
                    buttons = 210,
                    built = listOf(
                        BuiltDomain(spot = 2, helper = HelperDomain.WICK, level = 2, paid = 144),
                        BuiltDomain(
                            spot = 5,
                            helper = HelperDomain.PIP,
                            level = 3,
                            way = WayDomain.TEA_RAIN,
                            paid = 485,
                        ),
                    ),
                ),
            )

            dataSource.save(progress)

            assertEquals(progress, dataSource.getSave())
        }
    }

    @Test
    fun aSaveOfTheGameBeforeThisOneOpensAsANewGame() = runTest {
        kept["nest-guard"] = """
            {"buttons":268,"team":["PIP","MOSS","WICK","BRAM"],"room":"LIVING_ROOM","wave":7,
            "heroes":{"PIP":{"level":7,"tricks":["ROLLING_BOIL"],"gear":["COSY"]}},
            "found":["THIMBLE"],"fixes":["JAR"],"helpers":["LUNCH","SPINE"],"springCleans":1,
            "climb":{"floor":21,"best":26,"climbing":true},"earnedUntil":1766500000}
        """

        assertEquals(NestProgressDomain(), dataSource.getSave())
    }

    @Test
    fun aBrokenSaveStartsOver() = runTest {
        for (broken in listOf("not a save", """{"levelStars":[]}""", """{"bestWaves":"many"}""")) {
            kept["nest-guard"] = broken

            assertNull(dataSource.getSave())
        }
    }

    @Test
    fun whatMakesNoSenseIsLeftOutAndTheRestStays() = runTest {
        kept["nest-guard"] = """
            {"levelStars":{"UNDER_THE_TABLE":9,"THE_CELLAR":3},"upgrades":{"JAR":50,"HAT":1},
            "met":["BUNNY","DRAGON"],"run":{"level":"UNDER_THE_TABLE","wavesCome":3,"lives":5,
            "buttons":-4,"built":[{"spot":1,"helper":"PIP","level":8,"way":"WHIRL"},
            {"spot":1,"helper":"MOSS"},{"spot":2,"helper":"NOBODY"}]}}
        """

        val progress = assertNotNull(dataSource.getSave())
        assertEquals(mapOf(LevelDomain.UNDER_THE_TABLE to 3), progress.stars)
        assertEquals(mapOf(UpgradeDomain.JAR to 3), progress.upgrades)
        assertEquals(setOf(DustDomain.BUNNY), progress.met)
        val run = assertNotNull(progress.run)
        assertEquals(0, run.buttons)
        assertEquals(
            listOf(BuiltDomain(spot = 1, helper = HelperDomain.PIP, level = 3)),
            run.built,
        )
    }

    @Test
    fun aRoundThatCannotBeIsLetGo() = runTest {
        for (run in listOf(
            """{"level":"THE_CELLAR","wavesCome":3,"lives":5}""",
            """{"level":"UNDER_THE_TABLE","wavesCome":99,"lives":5}""",
            """{"level":"UNDER_THE_TABLE","wavesCome":3,"lives":0}""",
        )) {
            kept["nest-guard"] = """{"bestWaves":4,"run":$run}"""

            assertEquals(NestProgressDomain(bestWaves = 4), dataSource.getSave())
        }
    }
}
