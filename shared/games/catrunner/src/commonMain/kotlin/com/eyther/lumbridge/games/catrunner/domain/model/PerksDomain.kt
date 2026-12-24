package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * The small things a cat or a disguise is good for. Zero is nothing.
 *
 * @param longer how many seconds more each power lasts.
 * @param combo how many seconds longer a combo holds.
 * @param golden how many fish more a golden one is worth.
 * @param reach how much further a magnet pulls, as a part.
 * @param escape how much more getting away pays, as a part.
 * @param fish how much more every run pays, as a part.
 * @param shielded a run starts with a shield.
 */
data class PerksDomain(
    val longer: Map<PowerDomain, Float> = emptyMap(),
    val combo: Float = 0f,
    val golden: Int = 0,
    val reach: Float = 0f,
    val escape: Float = 0f,
    val fish: Float = 0f,
    val shielded: Boolean = false,
) {
    operator fun plus(other: PerksDomain) = PerksDomain(
        longer = PowerDomain.entries.associateWith { power ->
            (longer[power] ?: 0f) + (other.longer[power] ?: 0f)
        },
        combo = combo + other.combo,
        golden = golden + other.golden,
        reach = reach + other.reach,
        escape = escape + other.escape,
        fish = fish + other.fish,
        shielded = shielded || other.shielded,
    )
}
