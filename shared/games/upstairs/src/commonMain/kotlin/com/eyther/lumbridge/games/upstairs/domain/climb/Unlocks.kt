package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain

/** How close each thing the house can give up is. */
object Unlocks {
    /** From 0 to 1. */
    fun progress(unlock: UnlockDomain, record: StairsRecordDomain): Float {
        val (done, needed) = when (unlock) {
            UnlockDomain.PIP -> record.bosses to StairsTuning.PIP_BOSSES
            UnlockDomain.WICK -> record.highestMultiplier to StairsTuning.WICK_MULTIPLIER
            UnlockDomain.BRAM -> record.beaten to StairsTuning.BRAM_BEATEN
            UnlockDomain.PAPER_CLIP -> record.keepsakesFound to StairsTuning.CLIP_KEEPSAKES
            UnlockDomain.MUSIC_BOX -> record.hardestHit to StairsTuning.MUSIC_HIT
            UnlockDomain.RUBBER_BAND -> record.highestFloor to StairsTuning.BAND_FLOOR
            UnlockDomain.SOMEBODYS_TOOTH -> record.wins to StairsTuning.TOOTH_WINS
        }
        return (done.toFloat() / needed).coerceAtMost(1f)
    }

    internal fun earned(record: StairsRecordDomain): List<UnlockDomain> =
        UnlockDomain.entries.filter { it !in record.unlocked && progress(it, record) >= 1f }
}
