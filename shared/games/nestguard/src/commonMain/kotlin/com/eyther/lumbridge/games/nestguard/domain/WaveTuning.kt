package com.eyther.lumbridge.games.nestguard.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.battle.NestPlan
import com.eyther.lumbridge.games.nestguard.domain.battle.NestWave
import com.eyther.lumbridge.games.nestguard.domain.battle.WaveGroup
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.BIG_BUN
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.BUNDLE
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.BUNNY
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.CLUMP
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.CRUMB
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.DUKE
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.LEFT_SOCK
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.MOTH
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.NURSE
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.SNEAK
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain.SOCK
import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import kotlin.math.pow

/** What comes in, level by level and wave by wave. */
object WaveTuning {
    const val GROUPS_APART = 3f

    // The stairs. Every wave is this much tougher than the last, and every tenth has a boss.
    private const val STAIRS_BUTTONS = 260
    private const val STAIRS_START = 0.9f
    private const val STAIRS_GROWTH = 1.13f
    private const val STAIRS_BOSS_EVERY = 10
    private const val STAIRS_BOSS_PART = 0.45f
    private const val STAIRS_SEED = 7919

    /** Seconds between two of the same kind. */
    fun apart(dust: DustDomain): Float = when (dust) {
        CRUMB -> 0.32f
        SOCK, MOTH -> 0.7f
        BUNNY, SNEAK -> 0.85f
        CLUMP, NURSE -> 1.5f
        BUNDLE -> 1.8f
        BIG_BUN, LEFT_SOCK, DUKE -> 6f
    }

    fun plan(place: PlaceDomain): NestPlan = when (place) {
        is PlaceDomain.Level -> plan(place.level)
        is PlaceDomain.Stairs ->
            NestPlan(buttons = STAIRS_BUTTONS, waves = null, wave = ::stairsWave)
    }

    private fun plan(level: LevelDomain): NestPlan = when (level) {
        LevelDomain.UNDER_THE_TABLE -> level(
            buttons = 190,
            toughness = 0.85f,
            growth = 1.05f,
            wave(BUNNY to 5),
            wave(BUNNY to 8),
            wave(BUNNY to 9),
            wave(CRUMB to 16),
            wave(BUNNY to 7, CRUMB to 11),
            wave(CRUMB to 27),
            wave(BUNNY to 12),
            wave(BUNNY to 10, CRUMB to 22),
        )
        LevelDomain.BEHIND_THE_FRIDGE -> level(
            buttons = 200,
            toughness = 1.0f,
            growth = 1.09f,
            wave(BUNNY to 7),
            wave(CRUMB to 19),
            wave(SOCK to 5),
            wave(BUNNY to 8, SOCK to 4),
            wave(CRUMB to 24, BUNNY to 5),
            wave(SOCK to 11),
            wave(BUNNY to 14),
            wave(SOCK to 9, CRUMB to 24),
        )
        LevelDomain.ROUND_THE_DRAIN -> level(
            buttons = 200,
            toughness = 1.15f,
            growth = 1.14f,
            wave(BUNNY to 8),
            wave(CRUMB to 24),
            wave(BUNDLE to 2),
            wave(SOCK to 8, BUNNY to 5),
            wave(BUNDLE to 4),
            wave(BUNNY to 10, CRUMB to 19),
            wave(SOCK to 12),
            wave(BUNDLE to 4, BUNNY to 8),
            wave(BUNDLE to 7),
        )
        LevelDomain.THE_PILLOW -> level(
            buttons = 210,
            toughness = 1.2f,
            growth = 1.16f,
            wave(BUNNY to 9),
            wave(SOCK to 7),
            wave(CRUMB to 32),
            wave(BUNDLE to 4),
            wave(BUNNY to 10, SOCK to 7),
            wave(BUNDLE to 4, CRUMB to 22),
            wave(SOCK to 15),
            wave(BUNNY to 14, BUNDLE to 3),
            wave(BIG_BUN to 1, BUNNY to 6),
        )
        LevelDomain.UNDER_THE_SOFA -> level(
            buttons = 220,
            toughness = 1.4f,
            growth = 1.19f,
            wave(BUNNY to 10),
            wave(CLUMP to 2),
            wave(SOCK to 10),
            wave(CLUMP to 4, CRUMB to 16),
            wave(BUNDLE to 5),
            wave(BUNNY to 12, CLUMP to 3),
            wave(CLUMP to 7),
            wave(SOCK to 12, BUNDLE to 3),
            wave(CLUMP to 6, BUNNY to 12),
        )
        LevelDomain.BOTH_ENDS_OF_THE_RUG -> level(
            buttons = 240,
            toughness = 1.3f,
            growth = 1.19f,
            wave(BUNNY to 6, BUNNY to 5),
            wave(MOTH to 5),
            wave(CRUMB to 19, SOCK to 5),
            wave(MOTH to 5, BUNNY to 8),
            wave(CLUMP to 4, MOTH to 4),
            wave(BUNDLE to 4, SOCK to 7),
            wave(MOTH to 14),
            wave(BUNNY to 10, CLUMP to 5),
            wave(MOTH to 9, CRUMB to 27),
        )
        LevelDomain.ROUND_THE_LAMP -> level(
            buttons = 240,
            toughness = 1.35f,
            growth = 1.19f,
            wave(BUNNY to 10),
            wave(CRUMB to 30),
            wave(NURSE to 1, BUNNY to 8),
            wave(SOCK to 12),
            wave(NURSE to 2, CLUMP to 4),
            wave(MOTH to 11),
            wave(NURSE to 2, BUNDLE to 4),
            wave(BUNNY to 12, SOCK to 8),
            wave(NURSE to 4, CLUMP to 5, CRUMB to 14),
        )
        LevelDomain.THE_RADIATOR -> level(
            buttons = 250,
            toughness = 1.25f,
            growth = 1.16f,
            wave(SOCK to 6, SOCK to 5),
            wave(BUNNY to 8, CRUMB to 19),
            wave(CLUMP to 5),
            wave(MOTH to 7, SOCK to 7),
            wave(NURSE to 2, BUNNY to 12),
            wave(BUNDLE to 5, SOCK to 8),
            wave(SOCK to 20),
            wave(CLUMP to 5, NURSE to 2, MOTH to 6),
            wave(LEFT_SOCK to 1, SOCK to 8),
        )
        LevelDomain.NO_BULB -> level(
            buttons = 250,
            toughness = 1.3f,
            growth = 1.17f,
            wave(BUNNY to 11),
            wave(SNEAK to 4),
            wave(CRUMB to 32, SOCK to 5),
            wave(SNEAK to 6, BUNNY to 6),
            wave(CLUMP to 6),
            wave(MOTH to 12),
            wave(SNEAK to 10),
            wave(NURSE to 3, BUNDLE to 5),
            wave(SNEAK to 8, CLUMP to 5),
            wave(SNEAK to 8, SOCK to 14),
        )
        LevelDomain.TWO_WAYS_UP -> level(
            buttons = 270,
            toughness = 1.35f,
            growth = 1.17f,
            wave(BUNNY to 7, CRUMB to 16),
            wave(SOCK to 7, SOCK to 6),
            wave(MOTH to 6, BUNNY to 8),
            wave(CLUMP to 5, SNEAK to 5),
            wave(BUNDLE to 4, BUNDLE to 3),
            wave(NURSE to 2, CLUMP to 6),
            wave(SNEAK to 8, MOTH to 8),
            wave(CRUMB to 40, SOCK to 10),
            wave(NURSE to 3, BUNDLE to 5, CLUMP to 3),
            wave(MOTH to 12, SNEAK to 9),
        )
        LevelDomain.ROUND_THE_TRUNK -> level(
            buttons = 280,
            toughness = 1.05f,
            growth = 1.14f,
            wave(BUNNY to 8, SOCK to 5),
            wave(SNEAK to 5, CRUMB to 16),
            wave(MOTH to 9),
            wave(CLUMP to 5, BUNNY to 8),
            wave(NURSE to 2, SNEAK to 9),
            wave(BUNDLE to 5, SOCK to 8),
            wave(MOTH to 9, CLUMP to 4),
            wave(CRUMB to 35, NURSE to 3),
            wave(SNEAK to 12, BUNDLE to 4),
            wave(CLUMP to 8, MOTH to 9),
        )
        LevelDomain.THE_PHOTO_BOX -> level(
            buttons = 290,
            toughness = 1.25f,
            growth = 1.15f,
            wave(BUNNY to 12),
            wave(SOCK to 8, CRUMB to 19),
            wave(CLUMP to 5, MOTH to 4),
            wave(SNEAK to 9),
            wave(NURSE to 2, BUNDLE to 5),
            wave(MOTH to 13),
            wave(CLUMP to 7, SOCK to 9),
            wave(NURSE to 3, SNEAK to 8),
            wave(BUNDLE to 6, MOTH to 7),
            wave(DUKE to 1, BUNNY to 8, SNEAK to 5),
        )
    }

    private fun level(
        buttons: Int,
        toughness: Float,
        growth: Float,
        vararg waves: List<WaveGroup>,
    ) = NestPlan(
        buttons = buttons,
        waves = waves.size,
        wave = { index ->
            NestWave(groups = waves[index], toughness = toughness * growth.pow(index))
        },
    )

    private fun wave(vararg groups: Pair<DustDomain, Int>): List<WaveGroup> =
        groups.map { (dust, count) -> WaveGroup(dust = dust, count = count) }

    // Always the same waves in the same order, so that everybody's best is worth the same.
    private fun stairsWave(index: Int): NestWave {
        val dice = Dice(seed = (index + 1) * STAIRS_SEED)
        val toughness = STAIRS_START * STAIRS_GROWTH.pow(index)
        if ((index + 1) % STAIRS_BOSS_EVERY == 0) {
            val boss = listOf(BIG_BUN, LEFT_SOCK, DUKE)[index / STAIRS_BOSS_EVERY % 3]
            return NestWave(
                groups = wave(boss to 1, BUNNY to 6),
                toughness = toughness * STAIRS_BOSS_PART,
            )
        }
        val kinds = Stairs.filter { (_, from) -> index >= from }.map { (dust, _) -> dust }
        val groups = dice.shuffle(kinds).take(if (index < 6) 1 else 2)
        val size = (STAIRS_CROWD + index / 6f) / groups.size
        return NestWave(
            groups = groups.map { dust ->
                WaveGroup(dust = dust, count = (size * crowd(dust)).toInt().coerceAtLeast(1))
            },
            toughness = toughness,
        )
    }

    // From which wave on each kind is about.
    private val Stairs = listOf(
        BUNNY to 0,
        CRUMB to 1,
        SOCK to 2,
        BUNDLE to 4,
        CLUMP to 5,
        MOTH to 6,
        NURSE to 8,
        SNEAK to 11,
    )
    private const val STAIRS_CROWD = 9f

    // How many of it make as good a wave as one bunny.
    private fun crowd(dust: DustDomain): Float = when (dust) {
        CRUMB -> 2.2f
        BUNNY, SOCK, MOTH -> 1f
        SNEAK -> 0.8f
        BUNDLE, CLUMP, NURSE -> 0.5f
        BIG_BUN, LEFT_SOCK, DUKE -> 0f
    }
}
