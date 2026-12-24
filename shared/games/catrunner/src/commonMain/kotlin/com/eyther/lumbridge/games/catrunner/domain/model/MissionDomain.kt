package com.eyther.lumbridge.games.catrunner.domain.model

data class MissionDomain(val kind: MissionKindDomain, val level: Int = 0) {
    // Beyond the last it keeps asking for a little more.
    val goal: Int
        get() {
            val last = kind.goals.lastIndex
            return kind.goals[level.coerceAtMost(last)] +
                (level - last).coerceAtLeast(0) * kind.goals.first()
        }

    val pay: Int get() = FIRST_PAY + level * MORE_PAY

    /** @param pigeons every one landed on so far, this run included. */
    fun isDone(counts: RunCountsDomain, pigeons: Int): Boolean = goal <= when (kind) {
        MissionKindDomain.FAR -> counts.metres
        MissionKindDomain.SMASH -> counts.smashed
        MissionKindDomain.FISH -> counts.fish
        MissionKindDomain.CLOSE -> counts.closeShaves
        MissionKindDomain.PIGEONS -> pigeons
        MissionKindDomain.COMBO -> counts.bestCombo
        MissionKindDomain.ESCAPE -> counts.escapes
    }

    companion object {
        const val HARDEST = 9
        private const val FIRST_PAY = 30
        private const val MORE_PAY = 20
    }
}
