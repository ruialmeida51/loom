package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import kotlin.math.pow

/**
 * Every number that sets how hard a night is, but for the weapons, which are in
 * [StormWeaponTuning]. The bot tests play whole nights against these.
 */
object StormTuning {
    const val DAWN = 600f
    const val MOST_WEAPONS = 5
    const val MOST_ITEMS = 5
    const val LAST_LEVEL = 5
    const val PICKS = 3

    const val MOST_FOES = 180
    const val MOST_FOES_ENDLESS = 220
    const val MOST_SHOTS = 140
    const val MOST_CRUMBS = 150

    const val PIP_SECONDS = 200f
    const val DUCKS_CLEARED = 400f
    const val MARBLES_CHESTS = 2f

    const val SAFE_AFTER_HIT = 0.55f
    const val SAFE_AFTER_FALL = 3f
    const val COMBO_SECONDS = 2.2f
    const val COMBO_GIFT = 100
    const val COMBO_SHOWN = 15
    const val HERO_RADIUS = 11f
    const val BUTTON_CHANCE = 0.045f
    const val CROWN_SECONDS = 70f
    const val CROWN_SECONDS_ENDLESS = 42f
    const val GIFT_SECONDS = 15f
    const val FIRST_GIFT = 8f
    const val BOSS_BUTTONS = 25
    const val DAWN_BUTTONS = 100
    const val SKIP_BUTTONS = 5
    const val CHEST_BUTTONS = 10
    const val BISCUIT_PICK = 40
    const val BISCUIT_LIFE = 35
    const val FIRST_SWAPS = 2
    const val CROWNED_LIFE = 16
    const val CROWNED_SIZE = 1.8f

    private const val MINUTE = 60f
    private const val COMPANY_SECONDS = 150f

    val bossTimes: List<Float> = listOf(180f, 360f, DAWN)

    fun life(kind: StormKindDomain): Float = when (kind) {
        StormKindDomain.SLOW -> 12f
        StormKindDomain.QUICK -> 9f
        StormKindDomain.HEAVY -> 46f
        StormKindDomain.ZIGZAG -> 15f
    }

    fun speed(kind: StormKindDomain): Float = when (kind) {
        StormKindDomain.SLOW -> 50f
        StormKindDomain.QUICK -> 78f
        StormKindDomain.HEAVY -> 36f
        StormKindDomain.ZIGZAG -> 100f
    }

    fun radius(kind: StormKindDomain): Float = when (kind) {
        StormKindDomain.SLOW, StormKindDomain.QUICK -> 12f
        StormKindDomain.HEAVY -> 15f
        StormKindDomain.ZIGZAG -> 10f
    }

    fun harm(kind: StormKindDomain): Float = when (kind) {
        StormKindDomain.SLOW, StormKindDomain.ZIGZAG -> 8f
        StormKindDomain.QUICK -> 7f
        StormKindDomain.HEAVY -> 14f
    }

    fun crumbs(kind: StormKindDomain): Int = when (kind) {
        StormKindDomain.SLOW, StormKindDomain.QUICK -> 1
        StormKindDomain.HEAVY -> 3
        StormKindDomain.ZIGZAG -> 2
    }

    fun bossLife(boss: StormBossDomain): Float = when (boss) {
        StormBossDomain.BIG_BUN -> 560f
        StormBossDomain.LEFT_SOCK -> 930f
        StormBossDomain.DUKE -> 1610f
    }

    /** Who turns up. Each new kind comes some time after the one before. */
    fun kind(minutes: Float, roll: Float): StormKindDomain = when {
        minutes > 4.5f && roll < 0.12f -> StormKindDomain.ZIGZAG
        minutes > 2 && roll < 0.27f -> StormKindDomain.HEAVY
        minutes > 0.7f && roll < 0.5f -> StormKindDomain.QUICK
        else -> StormKindDomain.SLOW
    }

    /** After dawn everybody stays for the party. */
    fun company(seconds: Float, roll: Float): StormCompanyDomain {
        val entries = StormCompanyDomain.entries
        return if (seconds >= DAWN) {
            entries[(roll * entries.size).toInt()]
        } else {
            entries[(seconds / COMPANY_SECONDS).toInt()]
        }
    }

    fun toughness(seconds: Float): Float {
        val minutes = seconds / MINUTE
        return (1 + minutes * 1.1f + minutes * minutes * 0.36f) *
            1.32f.pow((minutes - 10).coerceAtLeast(0f))
    }

    fun quickness(seconds: Float): Float {
        val minutes = seconds / MINUTE
        return (1 + minutes.coerceAtMost(10f) * 0.045f) *
            (1 + (minutes - 10).coerceAtLeast(0f) * 0.07f)
    }

    fun harmAdded(seconds: Float): Float = seconds / MINUTE * 1.9f

    fun crowd(night: StormNightDomain): Int = (12 + night.seconds / MINUTE * 19).toInt()
        .coerceAtMost(mostFoes(night))

    fun mostFoes(night: StormNightDomain): Int =
        if (night.endless) MOST_FOES_ENDLESS else MOST_FOES

    /** Crumbs it takes to leave [level] behind. */
    fun crumbsFor(level: Int): Float =
        5 + level * 6.5f + level * level * 0.8f + (level - 22).coerceAtLeast(0) * level * 1.6f

    /** Later crumbs are worth more, or levels would stop coming. */
    fun crumbWorth(seconds: Float): Int = 1 + (seconds / 240).toInt()

    fun pay(night: StormNightDomain): Int = night.buttons + (night.seconds / 6).toInt()
}
