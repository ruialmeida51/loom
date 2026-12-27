package com.eyther.lumbridge.games.catrunner.data.local.model

import kotlinx.serialization.Serializable

/** Names instead of numbers, and a default for each field, so an older save still opens. */
@Serializable
internal data class SavedCat(
    val fish: Int = 0,
    val best: Int = 0,
    val runs: Int = 0,
    val pigeons: Int = 0,
    val missions: List<SavedMission> = emptyList(),
    val nextMission: String = "",
    val missionsDone: Int = 0,
    val disguises: List<String> = emptyList(),
    val worn: String? = null,
    val upgrades: Map<String, Int> = emptyMap(),
    val runners: List<String> = emptyList(),
    val runner: String? = null,
    val place: String? = null,
    val loot: Map<String, Int> = emptyMap(),
)
