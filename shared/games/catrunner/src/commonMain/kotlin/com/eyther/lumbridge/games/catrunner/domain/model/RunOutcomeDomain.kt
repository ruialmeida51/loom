package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * @param extraFish what the runner and the disguise brought in on top.
 * @param done the missions there were, and whether each is finished now.
 * @param progress with everything from this run in it.
 */
data class RunOutcomeDomain(
    val counts: RunCountsDomain,
    val points: Int,
    val record: Boolean,
    val extraFish: Int,
    val done: List<Pair<MissionDomain, Boolean>>,
    val progress: CatProgressDomain,
)
