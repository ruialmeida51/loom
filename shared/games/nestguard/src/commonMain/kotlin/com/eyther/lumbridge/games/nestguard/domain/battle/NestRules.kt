package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.BossDomain
import com.eyther.lumbridge.games.nestguard.domain.model.ClimbDomain
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroPowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.domain.model.LandingDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TrickDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt

private const val MINUTES_PER_HOUR = 60

/**
 * What everything is worth, costs and does at this point of [progress]. Upgrades, helpers, tricks
 * and landings all meet here.
 */
class NestRules(private val progress: NestProgressDomain) {
    val landing: LandingDomain? = climbing()?.let { climb -> landingOf(climb.floor) }
    internal val landingTuning = landing?.let(NestTuning::landing) ?: NestTuning.LandingTuning()

    // The wave within a room, or within ten floors of the stairs. The last one brings a boss.
    val wave: Int = climbing()?.let { climb ->
        (climb.floor - 1) % NestTuning.FLOORS_PER_LANDING + 1
    } ?: progress.wave

    val boss: BossDomain = climbing()?.let { climb ->
        val tens = (climb.floor - 1) / NestTuning.FLOORS_PER_LANDING
        BossDomain.entries[tens % BossDomain.entries.size]
    } ?: BossDomain.entries[progress.room.ordinal]

    val jarHours: Int = if (mended(HouseFixDomain.JAR)) 12 else 8

    // Buttons for one ordinary bit of dust.
    val buttonWorth: Double = landingTuning.buttons *
        NestTuning.BUTTONS_PER_STAGE.pow(stage() - 1) *
        1.25.pow(helpers(HelperDomain.POCKET)) *
        (if (mended(HouseFixDomain.WINDOW)) 1.25 else 1.0) *
        (if (progress.wearer(GearDomain.CROWN) != null) 1.2 else 1.0) *
        (if (progress.twist == TwistDomain.WINDY) 2.0 else 1.0)

    val idlePerHour: Double = buttonWorth * NestTuning.IDLE_PER_MINUTE * MINUTES_PER_HOUR

    // What dust can take, compared with the first wave.
    internal val toughness: Double = if (progress.climbing) {
        val floor = progress.climb?.floor ?: 0
        tougher(stages = RoomDomain.entries.size * NestTuning.WAVES - 1) *
            NestTuning.FIRST_FLOOR * NestTuning.TOUGHER_FLOOR.pow(floor)
    } else {
        tougher(stages = stage() - 1)
    }

    private val powers = mutableMapOf<HeroDomain, HeroPowerDomain>()

    fun helpers(helper: HelperDomain): Int {
        val climb = climbing()
        val chosen = if (climb != null) climb.helpers else progress.helpers
        return chosen.count { it == helper }
    }

    fun mended(fix: HouseFixDomain): Boolean = fix in progress.fixes

    /** Whether the hero who can do [trick] is here and has learned it. */
    fun knows(trick: TrickDomain): Boolean =
        trick.hero in progress.team && trick in progress.hero(trick.hero).tricks

    fun wears(hero: HeroDomain, gear: GearDomain): Boolean =
        gear in progress.hero(hero).gear.values

    fun power(hero: HeroDomain): HeroPowerDomain = powers.getOrPut(hero) {
        HeroPowerDomain(damage = damage(hero), pause = pause(hero), reach = reach(hero))
    }

    /** How long a big move takes to get ready, in seconds. */
    fun chargeNeeded(hero: HeroDomain): Float {
        var seconds = NestTuning.hero(hero).charge / landingTuning.charge
        seconds /= 1.25f.pow(helpers(HelperDomain.WIND))
        if (mended(HouseFixDomain.PHOTOS)) seconds /= 1.3f
        if (progress.twist == TwistDomain.HEAVY) seconds /= 1.5f
        if (wears(hero = hero, gear = GearDomain.NIGHTCAP)) seconds /= 2
        return seconds
    }

    fun levelCost(hero: HeroDomain): Int {
        val level = progress.hero(hero).level
        val cost = NestTuning.hero(hero).cost * NestTuning.COST_PER_LEVEL.pow(level - 1)
        return cost.roundToInt()
    }

    /** The first pair of tricks [hero] may choose from and has not. */
    fun openPair(hero: HeroDomain): Int? {
        val current = progress.hero(hero)
        return NestTuning.TRICK_LEVELS.indices.firstOrNull { pair ->
            current.level >= NestTuning.TRICK_LEVELS[pair] && current.trick(pair) == null
        }
    }

    fun trickLevel(pair: Int): Int = NestTuning.TRICK_LEVELS[pair]

    /** Buttons collected while nobody was looking. The jar holds only so many hours. */
    fun away(minutes: Long): Double {
        val counted = minutes.coerceIn(0L, (jarHours * MINUTES_PER_HOUR).toLong())
        return floor(counted * idlePerHour / MINUTES_PER_HOUR)
    }

    private fun climbing(): ClimbDomain? {
        val climb = progress.climb
        return if (climb != null && climb.climbing) climb else null
    }

    private fun stage(): Int {
        val climb = climbing()
        val rooms = RoomDomain.entries.size
        if (climb != null) return rooms * NestTuning.WAVES + climb.floor
        return progress.room.ordinal * NestTuning.WAVES + progress.wave
    }

    private fun tougher(stages: Int): Double {
        val waves = NestTuning.WAVES
        return NestTuning.TOUGHER_KITCHEN.pow(stages.coerceAtMost(waves)) *
            NestTuning.TOUGHER_LIVING_ROOM.pow((stages - waves).coerceIn(0, waves)) *
            NestTuning.TOUGHER_ATTIC.pow((stages - 2 * waves).coerceAtLeast(0))
    }

    private fun damage(hero: HeroDomain): Double {
        var damage = NestTuning.hero(hero).damage *
            NestTuning.DAMAGE_PER_LEVEL.pow(progress.hero(hero).level - 1) *
            (1 + NestTuning.STRONGER_SPRING_CLEAN * progress.springCleans) *
            1.2.pow(helpers(HelperDomain.LUNCH))
        if (mended(HouseFixDomain.CUSHION)) damage *= 1.15
        if (wears(hero = hero, gear = GearDomain.THIMBLE)) damage *= 1.25
        if (hero != HeroDomain.BRAM && knows(TrickDomain.TEAM_PLAYER)) damage *= 1.2
        if (hero == HeroDomain.WICK && knows(TrickDomain.BRIGHT_SPARK)) damage *= 3
        if (hero == HeroDomain.BRAM && knows(TrickDomain.STIFF_BRISTLES)) damage *= 1.5
        return damage
    }

    private fun pause(hero: HeroDomain): Float {
        var pause = NestTuning.hero(hero).pause / landingTuning.quickness
        pause /= 1.15f.pow(helpers(HelperDomain.MUSIC))
        if (mended(HouseFixDomain.RADIATOR)) pause /= 1.12f
        if (wears(hero = hero, gear = GearDomain.BELL)) pause /= 1.15f
        if (hero != HeroDomain.PIP && knows(TrickDomain.TEA_FOR_EVERYONE)) pause /= 1.2f
        if (hero == HeroDomain.MOSS && knows(TrickDomain.GROWTH_SPURT)) pause /= 1.35f
        if (hero == HeroDomain.BRAM && knows(TrickDomain.QUICK_FEET)) pause /= 1.35f
        return pause
    }

    private fun reach(hero: HeroDomain): Float {
        var reach = NestTuning.hero(hero).reach * landingTuning.reach
        if (wears(hero = hero, gear = GearDomain.COSY)) reach *= 1.2f
        if (hero == HeroDomain.MOSS && knows(TrickDomain.LONG_SPINES)) reach *= 1.35f
        return reach
    }

    companion object {
        fun landingOf(floor: Int): LandingDomain {
            val landings = LandingDomain.entries
            return landings[(floor - 1) / NestTuning.FLOORS_PER_LANDING % landings.size]
        }
    }
}
