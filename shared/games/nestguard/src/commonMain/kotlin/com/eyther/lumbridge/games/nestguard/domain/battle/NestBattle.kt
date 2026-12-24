package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.DustTuning
import com.eyther.lumbridge.games.nestguard.domain.HelperTuning
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.PowerTuning
import com.eyther.lumbridge.games.nestguard.domain.WaveTuning
import com.eyther.lumbridge.games.nestguard.domain.model.BuiltDomain
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestRunDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TouchDomain
import com.eyther.lumbridge.games.nestguard.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import kotlin.math.ceil

/**
 * One round, without a screen. It moves in [onFrame], always in steps of the same length, and the
 * same [dice] with the same choices play out the same way.
 *
 * @param run where to carry on from, or null to start afresh.
 */
class NestBattle(
    val place: PlaceDomain,
    private val progress: NestProgressDomain,
    dice: Dice,
    run: NestRunDomain? = null,
) {
    val map: NestMap = NestMaps.of(place)
    private val plan = WaveTuning.plan(place)
    private val board = NestBoard(map = map, dice = dice)
    private val helperWork = HelperWork(board)
    private val dustWork = DustWork(board)
    private val coming = mutableListOf<Coming>()
    private val readyIn = PowerDomain.entries.associateWith { 0f }.toMutableMap()
    private var unplayed = 0f

    val waves: Int? get() = plan.waves
    val foes: List<NestFoe> get() = board.foes
    val helpers: List<NestHelper> get() = board.helpers
    val puddles: List<HoneyPuddle> get() = board.puddles
    val allowedHelpers: Set<HelperDomain> = progress.helpers
    val allowedPowers: Set<PowerDomain> = progress.powers

    var buttons: Int = plan.buttons + progress.rank(UpgradeDomain.JAR) * NestTuning.JAR_BUTTONS
        private set
    var lives: Int = NestTuning.LIVES
        private set

    // How many waves have come in, the one on the path included.
    var wavesCome: Int = 0
        private set

    // Null while the first wave waits for the player, and once there is nothing more to come.
    var nextWaveIn: Float? = null
        private set
    var over: NestResult? = null
        private set
    var time: Float = 0f
        private set

    // The last moment without dust on the path. Null as long as there is nothing to keep.
    var kept: NestRunDomain? = run
        private set

    init {
        if (run != null) {
            wavesCome = run.wavesCome
            lives = run.lives
            buttons = run.buttons
            for (built in run.built) {
                if (built.spot in map.spots.indices) board.helpers += helper(built)
            }
        }
    }

    // Waves of which nothing is left. Calling them all at once does not count for more.
    val wavesHeld: Int
        get() = minOf(
            wavesCome,
            board.foes.minOfOrNull { it.wave } ?: wavesCome,
            coming.minOfOrNull { it.wave } ?: wavesCome,
        )

    // Null when there are no more.
    val nextWave: NestWave?
        get() = if (isLast) null else plan.wave(wavesCome)

    // What calling the next wave right now pays.
    val earlyButtons: Int
        get() = ceil((nextWaveIn ?: 0f) * NestTuning.BUTTONS_PER_SECOND_EARLY).toInt()

    private val isLast: Boolean get() = plan.waves == wavesCome

    fun takeEffects(): List<NestEffect> = board.effects.toList().also { board.effects.clear() }

    /** From 0, just used, to 1. */
    fun charged(power: PowerDomain): Float =
        1 - (readyIn.getValue(power) / readyAfter(power)).coerceIn(0f, 1f)

    fun helperOn(spot: Int): NestHelper? = board.helpers.firstOrNull { it.built.spot == spot }

    /** What [helper] could do on level 1, for the ring before it is built. */
    fun reach(helper: HelperDomain): Float =
        stats(BuiltDomain(spot = 0, helper = helper)).reach

    fun onFrame(seconds: Float) {
        unplayed += seconds
        while (unplayed >= NestTuning.STEP_SECONDS && over == null) {
            unplayed -= NestTuning.STEP_SECONDS
            step(NestTuning.STEP_SECONDS)
        }
        if (over != null) unplayed = 0f
    }

    fun onBuild(spot: Int, helper: HelperDomain): Boolean {
        val price = HelperTuning.price(helper)
        val free = spot in map.spots.indices && helperOn(spot) == null
        if (over != null || !free || helper !in allowedHelpers || price > buttons) return false
        buttons -= price
        val built = helper(BuiltDomain(spot = spot, helper = helper, paid = price))
        board.helpers += built
        board.effects += NestEffect.Built(at = built.at, helper = helper)
        return true
    }

    /** Whether [helper] is ready for one of its two ways and there are buttons for it. */
    fun canPickWay(helper: NestHelper): Boolean = helper.choosing &&
        WayDomain.of(helper.helper).any { way -> HelperTuning.wayPrice(way) <= buttons }

    fun onLevelUp(spot: Int): Boolean {
        val helper = helperOn(spot)
        val price = helper?.levelPrice
        if (over != null || price == null || price > buttons) return false
        change(
            helper = helper,
            built = helper.built.copy(level = helper.built.level + 1),
            price = price,
        )
        return true
    }

    fun onWay(spot: Int, way: WayDomain): Boolean {
        val helper = helperOn(spot)
        val price = HelperTuning.wayPrice(way)
        if (over != null || helper == null || !helper.choosing) return false
        if (way.helper != helper.helper || price > buttons) return false
        change(helper = helper, built = helper.built.copy(way = way), price = price)
        if (way == WayDomain.DOORSTOP) helper.doorstop = helperWork.doorstop(helper.at)
        return true
    }

    fun onSell(spot: Int): Boolean {
        val helper = helperOn(spot)
        if (over != null || helper == null) return false
        buttons += helper.worth
        board.helpers -= helper
        board.effects += NestEffect.Sold(at = helper.at, buttons = helper.worth)
        return true
    }

    /** Taps a helper awake. */
    fun onWoken(spot: Int): Boolean {
        val helper = helperOn(spot)
        if (helper == null || !helper.asleep) return false
        helper.asleepFor = 0f
        board.effects += NestEffect.Woken(helper.at)
        return true
    }

    fun onPower(power: PowerDomain, at: BoardSpot): Boolean {
        if (over != null || power !in allowedPowers || readyIn.getValue(power) > 0) return false
        readyIn[power] = readyAfter(power)
        val radius = PowerTuning.radius(power)
        board.effects += NestEffect.Cast(power = power, at = at)
        if (power == PowerDomain.HONEY) {
            board.puddles += HoneyPuddle(
                at = at,
                radius = radius,
                left = PowerTuning.HONEY_SECONDS,
            )
            return true
        }
        for (foe in board.near(at = at, reach = radius)) {
            foe.shownFor = maxOf(foe.shownFor, PowerTuning.SHOWN_SECONDS)
            if (power == PowerDomain.SCARE) {
                board.scare(foe = foe, seconds = PowerTuning.SCARED_SECONDS)
            } else {
                steam(foe)
            }
        }
        return true
    }

    /** Lets the next wave in, and pays for not waiting. */
    fun onNextWave(): Boolean {
        if (over != null || isLast) return false
        val early = earlyButtons
        buttons += early
        letIn(early)
        return true
    }

    private fun steam(foe: NestFoe) {
        val damage = PowerTuning.STEAM_DAMAGE *
            foe.toughness.coerceAtMost(PowerTuning.STEAM_GROWS_TO)
        board.hit(foe = foe, damage = damage, touch = TouchDomain.LIGHT)
        board.effects += NestEffect.Hit(at = foe.at, damage = damage.toInt())
    }

    private fun readyAfter(power: PowerDomain): Float = PowerTuning.readyAfter(power) *
        (1 - progress.rank(UpgradeDomain.WHISTLE) * PowerTuning.QUICKER_PER_RANK)

    private fun step(seconds: Float) {
        time += seconds
        for (power in PowerDomain.entries) {
            readyIn[power] = (readyIn.getValue(power) - seconds).coerceAtLeast(0f)
        }
        comeIn(seconds)
        helperWork.onStep(seconds)
        dustWork.onStep(seconds)
        board.foes += dustWork.takeFallen()
        for (puddle in board.puddles) puddle.left -= seconds
        board.puddles.removeAll { it.left <= 0 }
        clearAway()
        if (over == null) waitForNextWave(seconds)
    }

    private fun comeIn(seconds: Float) {
        for (next in coming) next.after -= seconds
        val here = coming.filter { it.after <= 0 }
        coming.removeAll(here)
        for (next in here) {
            board.foes += next.foe
            board.effects += NestEffect.Met(next.foe.dust)
        }
    }

    private fun clearAway() {
        val gone = board.foes.filter { it.gone }
        val arrived = board.foes.filter { !it.gone && it.left <= 0 }
        if (gone.isEmpty() && arrived.isEmpty()) return
        board.foes.removeAll { it.gone || it.left <= 0 }
        for (foe in gone) {
            buttons += foe.stats.reward
            board.foes += dustWork.leftovers(foe)
            board.effects += NestEffect.Beaten(
                at = foe.at,
                dust = foe.dust,
                reward = foe.stats.reward,
            )
        }
        for (foe in arrived) {
            lives = (lives - foe.stats.lives).coerceAtLeast(0)
            board.effects += NestEffect.GotIn(dust = foe.dust, lives = foe.stats.lives)
        }
        if (lives == 0) {
            val held = minOf(wavesHeld, arrived.minOfOrNull { it.wave } ?: wavesHeld)
            over = NestResult(won = false, stars = 0, wavesHeld = held, seconds = time)
        }
    }

    private fun waitForNextWave(seconds: Float) {
        val quiet = board.foes.isEmpty() && coming.isEmpty()
        if (isLast) {
            if (quiet) {
                over = NestResult(
                    won = true,
                    stars = NestTuning.stars(lives),
                    wavesHeld = wavesCome,
                    seconds = time,
                )
            }
            return
        }
        val left = (nextWaveIn ?: return) - seconds
        nextWaveIn = left
        if (left <= 0) letIn(early = 0)
    }

    private fun letIn(early: Int) {
        if (board.foes.isEmpty() && coming.isEmpty()) keep()
        val wave = plan.wave(wavesCome)
        wave.groups.forEachIndexed { groupIndex, group ->
            coming += arrivals(wave = wave, groupIndex = groupIndex, group = group)
        }
        if (wavesCome > 0) {
            buttons += NestTuning.WAVE_BUTTONS + wavesCome * NestTuning.MORE_WAVE_BUTTONS
        }
        wavesCome++
        nextWaveIn = if (isLast) null else NestTuning.WAVE_SECONDS
        board.effects += NestEffect.WaveCame(number = wavesCome, early = early)
    }

    // Groups take turns at the entrances, and everybody in one takes turns at its routes.
    private fun arrivals(
        wave: NestWave,
        groupIndex: Int,
        group: WaveGroup,
    ): List<Coming> {
        val routes = map.entrances[(groupIndex + wavesCome) % map.entrances.size]
        return List(group.count) { index ->
            Coming(
                after = groupIndex * WaveTuning.GROUPS_APART +
                    index * WaveTuning.apart(group.dust),
                wave = wavesCome,
                foe = NestFoe(
                    dust = group.dust,
                    stats = DustTuning.stats(group.dust),
                    route = routes[index % routes.size],
                    wave = wavesCome,
                    toughness = wave.toughness,
                    side = side(group.dust),
                ),
            )
        }
    }

    private fun side(dust: DustDomain): Float = if (dust.boss) {
        0f
    } else {
        board.dice.between(from = -DustWork.MOST_ASIDE, to = DustWork.MOST_ASIDE)
    }

    private fun keep() {
        if (wavesCome == 0) return
        kept = NestRunDomain(
            place = place,
            wavesCome = wavesCome,
            lives = lives,
            buttons = buttons,
            built = board.helpers.map { it.built },
        )
    }

    private fun change(helper: NestHelper, built: BuiltDomain, price: Int) {
        buttons -= price
        val paid = built.copy(paid = built.paid + price)
        helper.become(built = paid, stats = stats(paid))
        board.effects += NestEffect.Better(at = helper.at, way = built.way)
    }

    private fun helper(built: BuiltDomain): NestHelper {
        val at = map.spots[built.spot]
        val helper = NestHelper(built = built, at = at, stats = stats(built))
        if (built.way == WayDomain.DOORSTOP) helper.doorstop = helperWork.doorstop(at)
        return helper
    }

    private fun stats(built: BuiltDomain): HelperStats {
        val way = built.way
        val stats = if (way == null) {
            HelperTuning.stats(helper = built.helper, level = built.level)
        } else {
            HelperTuning.stats(way)
        }
        val rank = progress.rank(built.helper.upgrade)
        val further = if (built.helper == HelperDomain.WICK) HelperTuning.REACH_PER_RANK else 0f
        return stats.copy(
            damage = stats.damage * (1 + rank * HelperTuning.STRONGER_PER_RANK),
            reach = stats.reach * (1 + rank * further),
        )
    }

    private val HelperDomain.upgrade: UpgradeDomain
        get() = when (this) {
            HelperDomain.MOSS -> UpgradeDomain.SPINES
            HelperDomain.PIP -> UpgradeDomain.KETTLE
            HelperDomain.WICK -> UpgradeDomain.BULB
            HelperDomain.BRAM -> UpgradeDomain.BRISTLES
        }

    private class Coming(var after: Float, val wave: Int, val foe: NestFoe)
}
