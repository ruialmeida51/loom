package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.level.LevelBuilder
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.EscapeOutcomeDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LevelBestDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain

/** The levels one after another, and what the fish from them buy. */
internal class CatGame(start: CatProgressDomain) {
    var progress: CatProgressDomain = start
        private set
    var run: EscapeRun? = null
        private set

    // Set as soon as the cat is home.
    var outcome: EscapeOutcomeDomain? = null
        private set

    fun onLevel(level: Int): Boolean {
        if (level !in 1..progress.open) return false
        progress = progress.copy(level = level)
        return true
    }

    fun onStarted() {
        outcome = null
        run = EscapeRun(level = LevelBuilder(progress.level).build(), gear = progress.gear)
    }

    fun advance(seconds: Float): List<EscapeNewsDomain> {
        val current = run ?: return emptyList()
        current.advance(seconds)
        val news = current.takeNews()
        if (EscapeNewsDomain.CameHome in news) finish(current)
        return news
    }

    /** What the cat had so far counts. Null when there was nothing to leave. */
    fun onLeft(): CatProgressDomain? {
        val current = run ?: return null
        run = null
        if (outcome != null) return progress
        progress = progress.copy(fish = progress.fish + progress.paidFor(current.fish))
        return progress
    }

    fun onUpgrade(upgrade: UpgradeDomain): Boolean {
        val price = progress.priceOf(upgrade) ?: return false
        val level = progress.upgrades[upgrade] ?: 0
        return pay(price) { copy(upgrades = upgrades + (upgrade to level + 1)) }
    }

    fun onRunner(runner: RunnerDomain): Boolean {
        val price = if (runner in progress.runners) 0 else runner.price
        return pay(price) { copy(runners = runners + runner, runner = runner) }
    }

    fun onDisguise(disguise: DisguiseDomain): Boolean {
        val price = if (disguise in progress.disguises) 0 else disguise.price
        val worn = if (disguise == progress.worn) null else disguise
        return pay(price) { copy(disguises = disguises + disguise, worn = worn) }
    }

    private fun pay(price: Int, change: CatProgressDomain.() -> CatProgressDomain): Boolean {
        if (price > progress.fish) return false
        progress = progress.copy(fish = progress.fish - price).change()
        return true
    }

    private fun finish(run: EscapeRun) {
        val number = run.level.number
        val before = progress.bests[number]
        val best = LevelBestDomain(
            fish = maxOf(run.fish, before?.fish ?: 0),
            secrets = maxOf(run.secrets.size, before?.secrets ?: 0),
        )
        val paid = progress.paidFor(run.fish)
        outcome = EscapeOutcomeDomain(
            level = number,
            loot = run.level.loot,
            paid = paid,
            secrets = run.secrets.size,
            secretsOf = run.level.secrets,
            clean = run.isClean,
            isBest = before != null && run.fish > before.fish,
        )
        progress = progress.copy(
            fish = progress.fish + paid,
            open = maxOf(progress.open, number + 1),
            level = number + 1,
            bests = progress.bests + (number to best),
        )
    }
}
