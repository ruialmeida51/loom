package com.eyther.lumbridge.games.common.data.local

import com.eyther.lumbridge.games.common.data.fixtures.GameSaveFixture
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class LocalOwnBestsDataSourceTest {
    private val phone = GameSaveFixture()

    @Test
    fun bestNeverDrops() = runTest {
        val bests = bestsAt("home")

        bests.keep(game = GameDomain.CAT_RUNNER, best = 700)
        bests.keep(game = GameDomain.CAT_RUNNER, best = 90)

        assertEquals(mapOf(GameDomain.CAT_RUNNER to 700), bests.stream().first())
    }

    @Test
    fun whatWasSentIsNotSentAgainAfterARestart() = runTest {
        val bests = bestsAt("home")
        bests.keep(game = GameDomain.SOCK_MATCH, best = 12)
        bests.keep(game = GameDomain.BUTTON_BOX, best = 900)
        bests.markSent(mapOf(GameDomain.SOCK_MATCH to 12))

        val afterwards = bestsAt("home")

        assertEquals(mapOf(GameDomain.BUTTON_BOX to 900), afterwards.streamUnsent().first())
        assertEquals(expected = 2, actual = afterwards.stream().first().size)
    }

    @Test
    fun anotherHomeIsToldToo() = runTest {
        val bests = bestsAt("home")
        bests.keep(game = GameDomain.SOCK_MATCH, best = 12)
        bests.markSent(mapOf(GameDomain.SOCK_MATCH to 12))

        val elsewhere = bestsAt("the-coast")

        assertEquals(mapOf(GameDomain.SOCK_MATCH to 12), elsewhere.streamUnsent().first())
    }

    @Test
    fun whatCannotBeReadStartsOver() = runTest {
        phone.saved["bests"] = "not a score"

        assertEquals(emptyMap(), bestsAt("home").stream().first())
    }

    private fun bestsAt(home: String) =
        LocalOwnBestsDataSource(householdId = home, gameSaveDataSource = phone)
}
