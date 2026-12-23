package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.domain.model.SpotDomain

private const val LAST_COLUMN = 6

/**
 * Where the dust walks. The rooms have one layout each, and the stairs go round them and their
 * mirror images.
 */
data class NestLayout(val room: RoomDomain, val stairs: Boolean, val mirrored: Boolean) {
    // Names the spots kept for this layout.
    val key: String = listOf(
        if (stairs) "STAIRS" else "ROOM",
        room.name,
        if (mirrored) "MIRRORED" else "STRAIGHT",
    ).joinToString("_")

    val corners: List<SpotDomain>
        get() = corners(room).map { corner ->
            if (mirrored) corner.copy(column = LAST_COLUMN - corner.column) else corner
        }

    private fun corners(room: RoomDomain): List<SpotDomain> = when (room) {
        RoomDomain.KITCHEN -> path(
            1 to -3, 1 to 1, 5 to 1, 5 to 3, 1 to 3, 1 to 5, 5 to 5, 5 to 7, 3 to 7, 3 to 9,
        )
        RoomDomain.LIVING_ROOM -> path(
            5 to -3, 5 to 2, 1 to 2, 1 to 5, 3 to 5, 3 to 4, 5 to 4, 5 to 7, 1 to 7, 1 to 9, 3 to 9,
        )
        RoomDomain.ATTIC -> path(
            3 to -3, 3 to 0, 0 to 0, 0 to 2, 6 to 2, 6 to 5, 1 to 5, 1 to 7, 4 to 7, 4 to 9,
        )
    }

    private fun path(vararg corners: Pair<Int, Int>): List<SpotDomain> =
        corners.map { (column, row) -> SpotDomain(column = column, row = row) }

    companion object {
        fun of(progress: NestProgressDomain): NestLayout {
            val climb = progress.climb
            if (climb == null || !climb.climbing) {
                return NestLayout(room = progress.room, stairs = false, mirrored = false)
            }
            val turn = (climb.floor - 1) / NestTuning.FLOORS_PER_LAYOUT
            val rooms = RoomDomain.entries
            return NestLayout(
                room = rooms[(turn * 2 + 2) % rooms.size],
                stairs = true,
                mirrored = turn % 2 == 1,
            )
        }
    }
}
