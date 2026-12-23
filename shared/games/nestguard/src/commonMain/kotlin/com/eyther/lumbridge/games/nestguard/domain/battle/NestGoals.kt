package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.GoalDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain

private const val BOSS_NEAR = 8

/** Finds the one thing worth doing next. The first that is true wins. */
object NestGoals {
    fun next(progress: NestProgressDomain, rules: NestRules): GoalDomain =
        choice(progress = progress, rules = rules)
            ?: climb(progress)
            ?: level(progress = progress, rules = rules)
            ?: GoalDomain.BeatBoss(boss = rules.boss, part = roomPart(progress))

    private fun choice(progress: NestProgressDomain, rules: NestRules): GoalDomain? {
        if (progress.offer.isNotEmpty()) return GoalDomain.PickHelper(progress.climbing)
        val spare = progress.found.firstOrNull { gear -> progress.wearer(gear) == null }
        val bare = progress.team.firstOrNull { hero ->
            spare != null && spare.slot !in progress.hero(hero).gear
        }
        if (spare != null && bare != null) return GoalDomain.TryOn(gear = spare, hero = bare)
        val learner = progress.team.firstOrNull { hero -> rules.openPair(hero) != null }
        return learner?.let { hero -> GoalDomain.LearnTrick(hero) }
    }

    private fun climb(progress: NestProgressDomain): GoalDomain? {
        val climb = progress.climb
        if (climb == null || !climb.climbing) return null
        val floors = NestTuning.FLOORS_PER_LANDING
        val done = (climb.floor - 1) % floors
        val part = done.toFloat() / floors
        if (climb.best in 1 until climb.floor) return GoalDomain.NewBestFloor(part)
        return GoalDomain.ReachFloor(
            floor = climb.floor - 1 - done + floors,
            best = climb.best,
            part = part,
        )
    }

    // Whoever is closest to a new trick. Near the end of a room the boss matters more.
    private fun level(progress: NestProgressDomain, rules: NestRules): GoalDomain? {
        if (progress.wave >= BOSS_NEAR) return null
        val levels = NestTuning.TRICK_LEVELS
        val hero = progress.team
            .filter { hero -> progress.hero(hero).level < levels.last() }
            .minByOrNull { hero -> rules.levelsToTrick(progress.hero(hero).level) } ?: return null
        val level = progress.hero(hero).level
        val target = levels.first { it > level }
        val before = levels.lastOrNull { it <= level } ?: 1
        return GoalDomain.ReachLevel(
            hero = hero,
            level = target,
            part = (level - before).toFloat() / (target - before),
        )
    }

    private fun NestRules.levelsToTrick(level: Int): Int =
        NestTuning.TRICK_LEVELS.indices.map(::trickLevel).first { it > level } - level

    private fun roomPart(progress: NestProgressDomain): Float =
        (progress.wave - 1).toFloat() / NestTuning.WAVES
}
