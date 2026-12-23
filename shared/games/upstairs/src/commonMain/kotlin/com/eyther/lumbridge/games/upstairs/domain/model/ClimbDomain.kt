package com.eyther.lumbridge.games.upstairs.domain.model

import kotlin.math.floor
import kotlinx.datetime.LocalDate

/**
 * One climb, as it stands between two doors.
 *
 * @param seed carries the climb's own chance on, so the same door leads to the same room.
 * @param floor the lowest one is 0.
 * @param rooms the doors of this floor, from the bottom row up. The boss is above them.
 * @param path the door taken on each row so far.
 * @param day is set when this is the climb everyone gets that day.
 * @param endless the story is over and the attic goes on.
 */
data class ClimbDomain(
    val hero: HeroDomain,
    val seed: Int,
    val life: Int,
    val mostLife: Int,
    val deck: List<HeldCardDomain>,
    val keepsakes: List<KeepsakeDomain> = emptyList(),
    val buttons: Int = 0,
    val floor: Int = 0,
    val rooms: List<List<DoorDomain>> = emptyList(),
    val path: List<Int> = emptyList(),
    val stairs: Int = 0,
    val creaks: Int = 0,
    val day: LocalDate? = null,
    val endless: Boolean = false,
    val photographUsed: Boolean = false,
) {
    val row: Int get() = path.size
    val atBoss: Boolean get() = row == rooms.size

    fun has(keepsake: KeepsakeDomain): Boolean = keepsake in keepsakes

    /** From any door only the ones beside it and above it can be reached. */
    fun canOpen(row: Int, lane: Int): Boolean {
        val last = path.lastOrNull()
        return row == this.row && (atBoss || last == null || lane in last - 1..last + 1)
    }
}
