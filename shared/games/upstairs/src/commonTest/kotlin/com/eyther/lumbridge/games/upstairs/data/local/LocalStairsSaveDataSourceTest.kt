package com.eyther.lumbridge.games.upstairs.data.local

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.upstairs.domain.StairsBot
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartDailyClimbUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class LocalStairsSaveDataSourceTest {

    private val kept = mutableMapOf<String, String>()
    private val dataSource = LocalStairsSaveDataSource(
        gameSaveDataSource = object : GameSaveDataSource {
            override suspend fun load(key: String): String? = kept[key]

            override suspend fun save(key: String, value: String?) {
                if (value == null) kept.remove(key) else kept[key] = value
            }
        },
    )

    @Test
    fun aClimbComesBackAsItWas() = runTest {
        val record = StairsRecordDomain(
            hero = HeroDomain.WICK,
            unlocked = setOf(UnlockDomain.WICK),
            best = 14,
        )
        val day = LocalDate(year = 2026, month = 12, day = 24)
        val climb = StairsClimb(
            record = record,
            climb = StartDailyClimbUseCase()(record = record, day = day),
        )
        StairsBot(climb).play { it.climb.stairs == 3 }
        val save = StairsSaveDomain(record = climb.record, climb = climb.doorstep)

        dataSource.save(save)

        assertEquals(save, dataSource.getSave())
    }

    @Test
    fun aBrokenSaveStartsOver() = runTest {
        for (broken in listOf("not a save", """{"dailyDay":"someday"}""")) {
            kept["up-the-stairs"] = broken

            assertNull(dataSource.getSave())
        }
    }

    @Test
    fun aClimbWithADoorNobodyKnowsKeepsTheRecords() = runTest {
        kept["up-the-stairs"] = """{"best":9,"climb":{"hero":"MOSS","seed":1,"life":5,
            "mostLife":70,"deck":[],"rooms":[["TRAPDOOR"]]}}"""

        val save = dataSource.getSave()

        assertEquals(9, save?.record?.best)
        assertNull(save?.climb)
    }
}
