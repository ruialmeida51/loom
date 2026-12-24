package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NestMapTest {
    private val places = LevelDomain.entries.map { PlaceDomain.Level(it) } + PlaceDomain.Stairs

    @Test
    fun everySpotIsBesideThePathAndHasRoomForAFinger() {
        for (place in places) {
            val map = NestMaps.of(place)
            for (spot in map.spots) {
                assertTrue(spot.x in 22f..NestMap.WIDTH - 22 && spot.y in 22f..NestMap.HEIGHT - 22)
                val toPath = spot.distanceTo(map.onPath(spot))
                assertTrue(toPath >= 40, "$place: $spot is $toPath from the path")
                for (other in map.spots - spot) {
                    val apart = spot.distanceTo(other)
                    assertTrue(apart >= 62, "$place: $spot is $apart from $other")
                }
            }
        }
    }

    @Test
    fun everyWayComesFromOutsideAndEndsAtThePrize() {
        for (place in places) {
            val map = NestMaps.of(place)
            for (route in map.routes) {
                val start = route.at(0f)
                assertTrue(start.y < 0 || start.x < 0 || start.x > NestMap.WIDTH, "$place")
                assertTrue(route.end.distanceTo(map.end) < 5, "$place")
            }
        }
    }

    @Test
    fun someRoomsHaveTwoEntrancesAndSomeSplit() {
        val maps = places.map(NestMaps::of)
        assertTrue(maps.count { it.entrances.size > 1 } >= 3)
        assertTrue(maps.count { map -> map.entrances.any { it.size > 1 } } >= 2)
    }

    @Test
    fun aFingerFindsTheSpotItIsOn() {
        val map = NestMaps.of(PlaceDomain.Level(LevelDomain.UNDER_THE_TABLE))
        map.spots.forEachIndexed { index, spot ->
            assertEquals(index, map.spotAt(spot.copy(x = spot.x + 20, y = spot.y - 20)))
        }
        assertNull(map.spotAt(map.end))
    }
}
