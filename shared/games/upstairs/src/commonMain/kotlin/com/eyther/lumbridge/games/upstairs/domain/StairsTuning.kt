package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain

/**
 * Every number that makes a climb easier or harder.
 *
 * Aimed at: about half of the climbs won at the first setting by someone who looks at what is
 * coming, and longer climbs for those who carry on. `StairsBalanceTest` checks it.
 */
object StairsTuning {
    const val LIFE = 70
    const val STEAM = 3
    const val CARDS_A_TURN = 5
    const val MOST_IN_HAND = 9
    const val FIRST_BUTTONS = 40
    const val FLOORS_IN_STORY = 3
    const val LANES = 3
    const val CARDS_OFFERED = 3
    const val BOSS_FINDS = 3

    // Parts of all the life there is.
    const val TEA_HEALS = 0.32f
    const val LESS_TEA_HEALS = 0.22f
    const val BOSS_HEALS = 0.35f

    // How much more life and how much harder hits come with each floor and each row.
    const val LIFE_PER_FLOOR = 0.55f
    const val LIFE_PER_ROW = 0.08f
    const val HIT_PER_FLOOR = 0.38f
    const val HIT_PER_ROW = 0.04f
    const val ANGER_PER_FLOOR = 0.4f

    // On top of those, for each floor of the attic after the story.
    const val ATTIC_LIFE = 1.4f
    const val ATTIC_HIT = 1.2f
    const val ATTIC_BOSS_LIFE = 1.7f
    const val LIFE_SPREAD = 0.07f

    const val WEAK_HITS = 0.75f
    const val WEAK_FOE_HITS = 0.7f
    const val EXPOSED_TAKES = 1.5f
    const val EXPOSED_YOU_TAKE = 1.4f
    const val BURN_LEFT = 0.7f
    const val MOST_FOES = 3
    const val HIT_PER_CARD_PLAYED = 3
    const val COPY_BLOCK = 14
    const val COPY_BLOCK_PER_FLOOR = 6
    const val COPY_ANGER = 2

    const val SOCK_EVERY = 3
    const val TIMER_CARDS = 4
    const val KEY_CARDS = 3
    const val FEW_CARDS = 12
    const val JAM_HEALS = 6
    const val BELL_TURNS = 2
    const val TOOTH_STRENGTH = 3
    const val TOOTH_LIFE = 15
    const val NOTHING_LEFT_BUTTONS = 100

    const val OWN_SUIT_CHANCE = 0.5f
    const val PAY_FROM = 0.9f
    const val PAY_TO = 1.2f
    val CardPrices = 35..59
    val KeepsakePrices = 95..124
    const val LOSE_CARD_PRICE = 50

    // The harder settings, in the order they are added. Each one keeps those before it.
    const val CREAKS = 5
    const val CREAK_MORE_LIFE = 1
    const val CREAK_HARDER_HITS = 2
    const val CREAK_LESS_TEA = 3
    const val CREAK_FLUFF = 4
    const val CREAK_BOSSES = 5
    const val CREAK_FACTOR = 1.15f
    const val CREAK_BOSS_FACTOR = 1.3f

    const val PIP_BOSSES = 1
    const val WICK_MULTIPLIER = 8
    const val BRAM_BEATEN = 40
    const val CLIP_KEEPSAKES = 6
    const val MUSIC_HIT = 100
    const val BAND_FLOOR = 3
    const val TOOTH_WINS = 1

    val Bosses = listOf(FoeDomain.BIG_BUN, FoeDomain.LEFT_SOCK, FoeDomain.DUKE_DUSTIN)
    val Breathing = listOf(FoeDomain.HAUNTED_CABINET, FoeDomain.OLD_LIGHTS)
    val FirstFoes = listOf(
        listOf(FoeDomain.UNDER_BED_THING),
        listOf(FoeDomain.TOOTHED_SOCK, FoeDomain.POLITE_GHOST),
    )
    val Foes = listOf(
        listOf(FoeDomain.UNDER_BED_THING, FoeDomain.TOOTHED_SOCK),
        listOf(FoeDomain.SUSPICIOUS_PLUSH, FoeDomain.POLITE_GHOST),
        listOf(FoeDomain.TOOTHED_SOCK, FoeDomain.TOOTHED_SOCK, FoeDomain.POLITE_GHOST),
        listOf(FoeDomain.SUSPICIOUS_PLUSH, FoeDomain.UNDER_BED_THING),
        listOf(FoeDomain.UNDER_BED_THING, FoeDomain.UNDER_BED_THING, FoeDomain.TOOTHED_SOCK),
    )

    // What a door may hide on the middle rows, and on the last one before the boss.
    val MiddleDoors = listOf(
        DoorDomain.PLAIN,
        DoorDomain.PLAIN,
        DoorDomain.BREATHING,
        DoorDomain.AJAR,
        DoorDomain.AJAR,
        DoorDomain.WORKBENCH,
        DoorDomain.SWAP_TABLE,
        DoorDomain.COFFIN,
        DoorDomain.TEA,
    )
    val LastDoors = listOf(
        DoorDomain.TEA,
        DoorDomain.TEA,
        DoorDomain.SWAP_TABLE,
        DoorDomain.WORKBENCH,
        DoorDomain.COFFIN,
    )
    val StrongCards = listOf(
        CardDomain.SPOTLIGHT,
        CardDomain.KETTLE_SONG,
        CardDomain.UNDER_THE_RUG,
        CardDomain.GROW,
        CardDomain.TERRIBLE_IDEA,
    )

    fun life(foe: FoeDomain): Int = when (foe) {
        FoeDomain.UNDER_BED_THING -> 22
        FoeDomain.TOOTHED_SOCK -> 17
        FoeDomain.SUSPICIOUS_PLUSH -> 34
        FoeDomain.POLITE_GHOST -> 14
        FoeDomain.HAUNTED_CABINET -> 74
        FoeDomain.OLD_LIGHTS -> 62
        FoeDomain.BIG_BUN -> 118
        FoeDomain.LEFT_SOCK -> 170
        FoeDomain.DUKE_DUSTIN -> 250
    }

    fun pay(door: DoorDomain): Int = when (door) {
        DoorDomain.BOSS -> 60
        DoorDomain.BREATHING -> 32
        else -> 14
    }
}
