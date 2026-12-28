package com.eyther.lumbridge.games.catrunner.domain.level

import com.eyther.lumbridge.games.common.domain.chance.Dice

private const val SEED = 7_919
private const val SECOND_IDEA_FROM = 6
private const val LONG_CHASE_FROM = 9
private const val LEVELS_TO_A_CHASE = 3

/** The parts of a level in order. The first is made by hand, and after that they never run out. */
internal fun levelPlan(level: Int): List<LevelPart> =
    if (level == 1) firstLevel() else LevelPlan(level).parts()

private fun firstLevel(): List<LevelPart> = with(FirstPieces) {
    val climbs = ClimbPieces.climbs
    val highs = HighPieces.highs
    val drops = DropPieces.drops
    val chases = ChasePieces.chases
    stretch(tap, hold, climbs[0], highs[3]) + LevelPart.Lantern +
        stretch(slide, gap, drops[0], highs[0]) + LevelPart.Lantern +
        stretch(dash, RestPieces.power, climbs[1], highs[1], slam) + LevelPart.Lantern +
        stretch(climbs[3], DropPieces.under, drops[1], drops[2]) + LevelPart.Lantern +
        LevelPart.ChaseStarts + stretch(chases[0], chases[1])
}

private fun stretch(vararg pieces: LevelPiece): List<LevelPart> = pieces.map(LevelPart::Roofs)

/** Something known, what the level is about, up, along and down, twice, and then a chase. */
private class LevelPlan(private val level: Int) {
    private val dice = Dice(level * SEED)
    private val used = mutableSetOf<LevelPiece>()
    private val tier = LevelTuning.tierOf(level)
    private val harder = LevelTuning.ideaFrom(level)

    fun parts(): List<LevelPart> =
        stretch(known(), idea(0), fresh(ClimbPieces.climbs), fresh(HighPieces.highs)) +
            LevelPart.Lantern +
            stretch(fresh(RestPieces.rests), idea(1), secret(), fresh(ClimbPieces.climbs)) +
            LevelPart.Lantern +
            stretch(RestPieces.power, fresh(KnownPieces.tiers[tier]), fresh(HighPieces.highs)) +
            stretch(fresh(DropPieces.drops), idea(2), secret()) + secondIdea() +
            LevelPart.Lantern +
            stretch(fresh(DropPieces.drops), known()) +
            LevelPart.ChaseStarts + chase()

    private fun fresh(pieces: List<LevelPiece>): LevelPiece {
        val unused = pieces - used
        return dice.pick(unused.ifEmpty { pieces }).also { piece -> used += piece }
    }

    private fun known(): LevelPiece =
        fresh(KnownPieces.tiers[(tier - dice.below(2)).coerceAtLeast(0)])

    private fun secret(): LevelPiece = fresh(RestPieces.secrets)

    private fun idea(index: Int): LevelPiece {
        val idea = IdeaPieces.ideas[(level - 2) % IdeaPieces.ideas.size]
        return idea[(index + harder).coerceAtMost(idea.lastIndex)]
    }

    private fun secondIdea(): List<LevelPart> {
        if (level < SECOND_IDEA_FROM) return emptyList()
        val idea = dice.pick(IdeaPieces.ideas)
        return stretch(idea[harder.coerceAtMost(idea.lastIndex)])
    }

    private fun chase(): List<LevelPart> {
        val chases = ChasePieces.chases.take(2 + level / LEVELS_TO_A_CHASE)
        val times = if (level < LONG_CHASE_FROM) 2 else 3
        return List(times) { LevelPart.Roofs(fresh(chases)) }
    }
}
