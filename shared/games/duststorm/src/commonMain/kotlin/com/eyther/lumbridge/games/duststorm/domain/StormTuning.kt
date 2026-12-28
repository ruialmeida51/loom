package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Every number that sets how hard a night is, but for the weapons, which are in
 * [StormWeaponTuning]. The bot tests play whole nights against these.
 */
object StormTuning {
    const val DAWN = 600f
    const val MOST_WEAPONS = 6
    const val MOST_ITEMS = 6
    const val LAST_LEVEL = 5
    const val PICKS = 3
    const val MOST_FOES = 230
    const val MOST_FOES_ENDLESS = 280
    const val MOST_SHOTS = 170
    const val MOST_POOLS = 40
    const val MOST_CRUMBS = 160
    const val SAFE_AFTER_HIT = 0.55f
    const val SAFE_AFTER_FALL = 3f
    const val HURT_SECONDS = 0.12f
    const val COMBO_SECONDS = 2.2f
    const val COMBO_GIFT = 100
    const val COMBO_SHOWN = 15
    const val HERO_RADIUS = 11f
    const val BUTTON_CHANCE = 0.035f
    const val BOSS_BUTTONS = 25
    const val DAWN_BUTTONS = 100
    const val SKIP_BUTTONS = 5
    const val CHEST_BUTTONS = 10
    const val PURSE_BUTTONS = 10
    const val BISCUIT_PICK = 40
    const val BISCUIT_LIFE = 35
    const val CLOCK_SECONDS = 6f
    const val CHILLI_SECONDS = 8f
    const val FIRST_SWAPS = 2
    const val FIRST_REFUSALS = 1
    const val CROWNED_LIFE = 16
    const val CROWNED_SIZE = 1.8f
    const val BOX_SECONDS = 7f
    const val MOST_BOXES = 6
    const val BOX_LOOKS = 3
    const val FIRST_HERD = 75f
    const val RINGS_FROM = 2.5f
    const val RING = 26
    const val RUNNER_SECONDS = 7f
    const val WALL_SECONDS = 13f
    const val SPITS = 12
    const val SPIT_SECONDS = 4f
    const val BURST_REACH = 48f
    const val BURST_CHANCE = 0.2f
    const val PETTY_REACH = 110f
    const val PETTY_HARM = 6f
    const val PAGES_APART = 0.35f

    // What it takes to find things.
    const val PIP_SECONDS = 200f
    const val DUCKS_CLEARED = 400f
    const val MARBLES_CHESTS = 2f
    const val KITCHEN_SECONDS = 300f
    const val IDEAS_LEVEL = 18f
    const val HANGER_BOXES = 40f
    const val ROOM_SECONDS = 240f
    const val ALARM_LEVEL = 30f
    const val FATIMA_CLEARED = 5_000f
    const val NUMBER_SIX_EVOLVED = 5f

    private const val WILD_PAY = 1.5f
    private const val MINUTE = 60f
    private const val COMPANY_SECONDS = 150f
    private const val CROWN_SECONDS = 70f
    private const val CROWN_SECONDS_ENDLESS = 42f

    // The crowd comes in waves, and gives a little time to breathe in between.
    private const val WAVE_SECONDS = 25f
    private val waves = listOf(0.8f, 1f, 1.3f, 1f)
    val bossTimes: List<Float> = listOf(180f, 360f, DAWN)
    val ideaTimes: List<Float> = listOf(0f, 200f, 400f)

    fun life(kind: StormKindDomain): Float = when (kind) {
        StormKindDomain.SLOW -> 12f
        StormKindDomain.QUICK -> 9f
        StormKindDomain.HEAVY -> 46f
        StormKindDomain.ZIGZAG -> 15f
        StormKindDomain.RUNNER -> 6f
        StormKindDomain.WALL -> 26f
    }

    fun speed(kind: StormKindDomain): Float = when (kind) {
        StormKindDomain.SLOW -> 50f
        StormKindDomain.QUICK -> 78f
        StormKindDomain.HEAVY -> 36f
        StormKindDomain.ZIGZAG -> 100f
        StormKindDomain.RUNNER -> 165f
        StormKindDomain.WALL -> 13f
    }

    fun radius(kind: StormKindDomain): Float = when (kind) {
        StormKindDomain.SLOW, StormKindDomain.QUICK, StormKindDomain.WALL -> 12f
        StormKindDomain.HEAVY -> 15f
        StormKindDomain.ZIGZAG, StormKindDomain.RUNNER -> 10f
    }

    fun harm(kind: StormKindDomain): Float = when (kind) {
        StormKindDomain.SLOW, StormKindDomain.ZIGZAG, StormKindDomain.WALL -> 8f
        StormKindDomain.QUICK, StormKindDomain.RUNNER -> 7f
        StormKindDomain.HEAVY -> 14f
    }

    fun crumbs(kind: StormKindDomain): Int = when (kind) {
        StormKindDomain.SLOW,
        StormKindDomain.QUICK,
        StormKindDomain.RUNNER,
        StormKindDomain.WALL -> 1
        StormKindDomain.HEAVY -> 3
        StormKindDomain.ZIGZAG -> 2
    }

    fun bossLife(boss: StormBossDomain): Float = when (boss) {
        StormBossDomain.BIG_BUN -> 560f
        StormBossDomain.LEFT_SOCK -> 930f
        StormBossDomain.DUKE -> 1610f
        StormBossDomain.FRIDGE -> 2000f
        StormBossDomain.WARDROBE -> 2300f
        StormBossDomain.GNOME -> 2500f
    }

    /** Who turns up. Each new kind comes some time after the one before. */
    fun kind(minutes: Float, roll: Float): StormKindDomain = when {
        minutes > 4.5f && roll < 0.12f -> StormKindDomain.ZIGZAG
        minutes > 2 && roll < 0.27f -> StormKindDomain.HEAVY
        minutes > 0.7f && roll < 0.5f -> StormKindDomain.QUICK
        else -> StormKindDomain.SLOW
    }

    /** After dawn everybody stays for the party. */
    fun company(night: StormNightDomain, roll: Float): StormCompanyDomain {
        val companies = night.room.companies
        return if (night.seconds >= DAWN) {
            companies[(roll * companies.size).toInt()]
        } else {
            companies[(night.seconds / COMPANY_SECONDS).toInt()]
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

    fun burstHarm(seconds: Float): Float = 14 * toughness(seconds)

    fun crowd(night: StormNightDomain): Int {
        val wave = waves[(night.seconds / WAVE_SECONDS).toInt() % waves.size]
        return ((13 + night.seconds / MINUTE * 23) * wave).toInt().coerceAtMost(mostFoes(night))
    }

    fun mostFoes(night: StormNightDomain): Int =
        if (night.endless) MOST_FOES_ENDLESS else MOST_FOES

    fun crownWait(night: StormNightDomain): Float =
        if (night.endless) CROWN_SECONDS_ENDLESS else CROWN_SECONDS

    fun herdWait(night: StormNightDomain): Float = if (night.endless) 28f else 48f

    fun stampede(seconds: Float): Int = (14 + seconds / MINUTE * 2.4f).toInt().coerceAtMost(45)

    /** What a combo leaves behind. */
    fun gift(roll: Float): StormLootDomain = when {
        roll < 0.35f -> StormLootDomain.BISCUIT
        roll < 0.6f -> StormLootDomain.MAGNET
        roll < 0.8f -> StormLootDomain.DUSTER
        roll < 0.9f -> StormLootDomain.CLOCK
        else -> StormLootDomain.CHILLI
    }

    /** What is in a box. Mostly a button, as in any drawer. */
    fun inBox(roll: Float): StormLootDomain = when {
        roll < 0.45f -> StormLootDomain.BUTTON
        roll < 0.57f -> StormLootDomain.PURSE
        roll < 0.75f -> StormLootDomain.BISCUIT
        roll < 0.83f -> StormLootDomain.MAGNET
        roll < 0.9f -> StormLootDomain.DUSTER
        roll < 0.95f -> StormLootDomain.CLOCK
        else -> StormLootDomain.CHILLI
    }

    /** How many things are in a chest. */
    fun inChest(roll: Float): Int = when {
        roll < 0.06f -> 5
        roll < 0.38f -> 3
        else -> 1
    }

    /** Crumbs it takes to leave [level] behind. */
    fun crumbsFor(level: Int): Float =
        5 + level * 6.5f + level * level * 1.6f + (level - 22).coerceAtLeast(0) * level * 4f

    /** Later crumbs are worth more, or levels would stop coming. */
    fun crumbWorth(seconds: Float): Int = 1 + (seconds / 240).toInt()

    /** Buttons for a night: what was found, and something for every second of it. */
    fun pay(night: StormNightDomain): Int =
        night.buttons + (night.seconds / 6 * worth(night)).toInt()

    /** What [buttons] come to in the room of this [night]. */
    fun roomPrize(buttons: Int, night: StormNightDomain): Int =
        (buttons * worth(night)).roundToInt()

    /** How much more a button is worth tonight. */
    fun worth(night: StormNightDomain): Float =
        night.room.pay * if (night.wild) WILD_PAY else 1f
}
