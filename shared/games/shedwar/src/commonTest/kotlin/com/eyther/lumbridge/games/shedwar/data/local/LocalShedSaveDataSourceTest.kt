package com.eyther.lumbridge.games.shedwar.data.local

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import com.eyther.lumbridge.games.shedwar.domain.model.StreetDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class LocalShedSaveDataSourceTest {

    private val saves = mutableMapOf<String, String>()
    private val shedSaveDataSource = LocalShedSaveDataSource(
        gameSaveDataSource = object : GameSaveDataSource {
            override suspend fun load(key: String): String? = saves[key]

            override suspend fun save(key: String, value: String?) {
                if (value == null) saves.remove(key) else saves[key] = value
            }
        },
    )

    @Test
    fun aRecordComesBackAsItWasSaved() = runTest {
        val record = ShedRecordDomain(
            wins = mapOf(FeudDomain.SQUABBLE to 3, FeudDomain.WAR to 1),
            quickest = mapOf(FeudDomain.SQUABBLE to 241, FeudDomain.WAR to 402),
            bestStreet = 5,
            street = StreetDomain(
                number = 6,
                age = AgeDomain.ARCADE,
                coins = 940,
                experience = 120,
                turrets = listOf(AgeDomain.ARCADE, AgeDomain.PAWS),
                places = 2,
                lifePart = 0.7f,
            ),
        )
        shedSaveDataSource.save(record)

        assertEquals(record, shedSaveDataSource.load())
    }

    @Test
    fun aBrokenSaveIsNoSave() = runTest {
        saves["war-of-the-sheds"] = "{\"wins\":"

        assertNull(shedSaveDataSource.load())
    }
}
