package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunCountsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunOutcomeDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain

/** One person's cat: the run it is on, and what it gets out of it. */
class CatGame(start: CatProgressDomain) {
    private val told = mutableSetOf<MissionDomain>()

    var progress: CatProgressDomain = start
        private set

    var run: RoofRun? = null
        private set

    fun onStarted(seed: Int) {
        told.clear()
        run = RoofRun(seed = seed, place = progress.place, gear = progress.gear)
    }

    /** Runs on, and says what happened, missions included. */
    fun advance(seconds: Float): List<RunNewsDomain> {
        val current = run ?: return emptyList()
        current.advance(seconds)
        val finished = progress.missions.filter { mission ->
            mission !in told && isDone(mission, current.counts)
        }
        told += finished
        return current.takeNews() + finished.map(RunNewsDomain::MissionDone)
    }

    /** Ends the run where it is and hands out what it earned. Null when there is none. */
    fun onEnded(): RunOutcomeDomain? {
        val ended = run ?: return null
        run = null
        val counts = ended.counts
        val done = progress.missions.map { mission -> mission to isDone(mission, counts) }
        val paid = done.sumOf { (mission, isDone) -> if (isDone) mission.pay else 0 }
        val extra = (counts.fish * progress.gear.perks.fish).toInt()
        val record = counts.metres > progress.best
        val kinds = LootDomain.entries.filter { it in progress.loot || it in counts.loot }
        progress = progress.copy(
            fish = progress.fish + counts.fish + extra + paid,
            best = maxOf(progress.best, counts.metres),
            runs = progress.runs + 1,
            pigeons = progress.pigeons + counts.pigeons,
            loot = kinds.associateWith { loot ->
                (progress.loot[loot] ?: 0) + (counts.loot[loot] ?: 0)
            },
        )
        for ((mission, isDone) in done) if (isDone) replace(mission)
        return RunOutcomeDomain(
            counts = counts,
            points = ended.points.toInt(),
            record = record,
            extraFish = extra,
            done = done,
            progress = progress,
        )
    }

    /** Runs there from now on, once it is open. */
    fun onPlace(place: PlaceDomain): Boolean {
        if (!progress.isOpen(place)) return false
        progress = progress.copy(place = place)
        return true
    }

    /** Buys it when it is not yours yet, and puts it on or takes it off when it is. */
    fun onDisguise(disguise: DisguiseDomain): Boolean {
        val owned = disguise in progress.disguises
        if (!owned && progress.fish < disguise.price) return false
        progress = if (owned) {
            progress.copy(worn = if (progress.worn == disguise) null else disguise)
        } else {
            progress.copy(
                fish = progress.fish - disguise.price,
                disguises = progress.disguises + disguise,
                worn = disguise,
            )
        }
        return true
    }

    /** Buys the next level. */
    fun onUpgrade(upgrade: UpgradeDomain): Boolean {
        val price = progress.priceOf(upgrade) ?: return false
        if (progress.fish < price) return false
        val level = (progress.upgrades[upgrade] ?: 0) + 1
        progress = progress.copy(
            fish = progress.fish - price,
            upgrades = progress.upgrades + (upgrade to level),
        )
        return true
    }

    /** Buys them when they are not yours yet, and sends them out next either way. */
    fun onRunner(runner: RunnerDomain): Boolean {
        val price = if (runner in progress.runners) 0 else runner.price
        if (progress.fish < price) return false
        progress = progress.copy(
            fish = progress.fish - price,
            runners = progress.runners + runner,
            runner = runner,
        )
        return true
    }

    private fun isDone(mission: MissionDomain, counts: RunCountsDomain): Boolean =
        mission.isDone(counts = counts, pigeons = progress.pigeons + counts.pigeons)

    // They come round in order and get harder each time they have all been round.
    private fun replace(mission: MissionDomain) {
        val kinds = MissionKindDomain.entries
        val done = progress.missionsDone + 1
        var next = MissionDomain(
            kind = progress.nextMission,
            level = (done / kinds.size).coerceAtMost(MissionDomain.HARDEST),
        )
        // Pigeons are never forgotten, so a level can be done before it is asked for.
        while (next.kind == MissionKindDomain.PIGEONS && next.goal <= progress.pigeons) {
            next = next.copy(level = next.level + 1)
        }
        val missions = progress.missions.map { if (it == mission) next else it }
        val open = missions.map(MissionDomain::kind)
        val after = generateSequence(next.kind) { kinds[(it.ordinal + 1) % kinds.size] }
        progress = progress.copy(
            missions = missions,
            missionsDone = done,
            nextMission = after.first { it !in open },
        )
    }
}
