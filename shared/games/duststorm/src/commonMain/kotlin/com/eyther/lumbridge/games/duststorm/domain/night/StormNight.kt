package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.StormWeaponTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.floor

private const val DAWN_BREAKS = 2.2f
private const val HEAL_LIMIT = 0.5f
private const val SPIT_RADIUS = 9f
private const val PETTY_REACH = 110f
private const val PETTY_HARM = 6f
private const val BURST_CHANCE = 0.2f

/**
 * One night, without a screen. The hero walks where they are told, and everything else happens by
 * itself in [onFrame].
 *
 * @param weapons those that can turn up tonight.
 * @param hasIdeas whether there are bad ideas to be had.
 */
class StormNight(
    start: StormNightDomain,
    private val upgrades: Map<StormUpgradeDomain, Int>,
    weapons: List<StormWeaponDomain>,
    private val hasIdeas: Boolean,
    private val dice: Dice,
) {
    private val room = StormField(upgrades = upgrades, night = start)
    private val crowd = StormCrowd(field = room, dice = dice)
    private val calendar = StormCalendar(field = room, crowd = crowd, dice = dice)
    private val arms = StormArms(field = room, dice = dice, onHurt = ::hurt)
    private val bag = StormBag(weapons = weapons, dice = dice)
    private val floor = StormFloor(field = room, dice = dice, onDust = ::dust, onChest = ::open)
    private val bursts = mutableListOf<StormFoe>()
    private var safeFor = 1.5f
    private var comboLeft = 0f
    private var dawnIn: Float? = null
    val progress: StormNightDomain get() = room.night
    var page: StormPage = StormPage.Walking
        private set
    var combo = 0
        private set
    val walking: StormWay get() = room.way
    val rules: StormRules get() = room.rules
    val x: Float get() = room.x
    val y: Float get() = room.y
    val facing: Float get() = room.facing
    val foes: List<StormFoe> get() = room.foes
    val shots: List<StormShot> get() = room.shots
    val spits: List<StormSpit> get() = room.spits
    val puffs: List<StormPuff> get() = room.puffs
    val pools: List<StormPool> get() = room.pools
    val robots: List<StormRobot> get() = room.robots
    val crumbs: List<StormCrumb> get() = room.crumbs
    val loot: List<StormLoot> get() = room.loot
    val boxes: List<StormBox> get() = room.boxes
    val lying: List<StormLying> get() = floor.lying
    val ducks: List<StormDuck> get() = room.ducks
    val beam: Float get() = room.beam
    val cushions: Int get() = room.cushions
    val isSafe: Boolean get() = safeFor > 0
    val isStopped: Boolean get() = room.stoppedFor > 0

    // From 0 to 1 while the sun comes up.
    val sunrise: Float get() = dawnIn?.let { 1 - it / DAWN_BREAKS } ?: 0f

    // How far the lamplight goes, or null without it.
    val lightReach: Float?
        get() = progress.weapons[StormWeaponDomain.LIGHT]?.let { arm ->
            StormWeaponTuning.reach(StormWeaponDomain.LIGHT, arm) * rules.reach
        }

    init {
        if (start.seconds == 0f) room.news += StormNews.Started(start.room)
    }

    /**
     * As it can be carried on later. A level that is still to be chosen for is asked again, and
     * once the sun has come up it does not come up twice.
     */
    fun kept(): StormNightDomain = progress.copy(
        owed = progress.owed + if (page is StormPage.Level) 1 else 0,
        thought = progress.thought - if (page is StormPage.Idea) 1 else 0,
        endless = progress.endless || progress.won,
    )

    fun takeEffects(): List<StormEffect> = room.effects.toList().also { room.effects.clear() }

    fun takeNews(): List<StormNews> = room.news.toList().also { room.news.clear() }

    fun onFrame(seconds: Float, way: StormWay) {
        if (page != StormPage.Walking) return
        walk(way = way, seconds = seconds)
        if (dawnIn == null) calendar.bringIn(seconds)
        room.grid.fill(room.foes)
        crowd.walk(seconds)
        touch(seconds)
        if (page != StormPage.Walking) return
        arms.fire(seconds)
        arms.fly(seconds)
        burst()
        for (puff in room.puffs) puff.age += seconds
        room.puffs.removeAll { it.age >= it.life }
        room.foes.removeAll { !it.alive }
        floor.gather(seconds)
        if (page == StormPage.Walking) breakDawn(seconds)
        if (page == StormPage.Walking && dawnIn == null) think()
        if (page == StormPage.Walking) learn()
    }

    fun onIdea(idea: StormIdeaDomain) {
        if (page !is StormPage.Idea) return
        val mostBefore = rules.mostLife
        room.night = progress.copy(ideas = progress.ideas + idea)
        room.night = progress.copy(life = progress.life * rules.mostLife / mostBefore)
        walkOn()
    }

    /** Two fingers can choose at once, but a level gives one thing. */
    fun onPick(pick: StormPickDomain) {
        if (page !is StormPage.Level) return
        room.taking(pick)
        walkOn()
    }

    fun onSwapPicks() {
        if (progress.swaps == 0 || page !is StormPage.Level) return
        room.night = progress.copy(swaps = progress.swaps - 1)
        page = StormPage.Level(bag.deal(progress))
    }

    /** Sends [pick] away for the rest of the night, and offers something else. */
    fun onRefuse(pick: StormPickDomain) {
        if (progress.refusals == 0 || page !is StormPage.Level) return
        room.night = progress.copy(
            refusals = progress.refusals - 1,
            refused = progress.refused + pick,
        )
        page = StormPage.Level(bag.deal(progress))
    }

    fun onSkip() {
        if (page !is StormPage.Level) return
        room.night = progress.copy(buttons = progress.buttons + StormTuning.SKIP_BUTTONS)
        walkOn()
    }

    fun walkOn() {
        page = StormPage.Walking
        safeFor = maxOf(safeFor, 0.8f)
    }

    /** Closes the curtains: the night goes on for as long as the hero does. */
    fun onNoDawn() {
        if (page != StormPage.Dawn) return
        room.night = progress.copy(endless = true)
        room.news += StormNews.NoDawn
        walkOn()
    }

    /** Stops the night for good, with everything it brought in. */
    fun onEnded() {
        page = StormPage.Over
    }

    private fun walk(way: StormWay, seconds: Float) {
        room.way = way
        if (way != StormWay.Still) room.facing = atan2(way.y, way.x)
        safeFor -= seconds
        comboLeft -= seconds
        room.stoppedFor -= seconds
        room.fireFor -= seconds
        if (comboLeft <= 0) combo = 0
        val rules = rules
        room.x += way.x * rules.walk * seconds
        room.y += way.y * rules.walk * seconds
        room.night = progress.copy(seconds = progress.seconds + seconds)
        room.heal(rules.healing * seconds)
    }

    private fun touch(seconds: Float) {
        for (spit in room.spits) {
            spit.age += seconds
            spit.x += spit.speedX * seconds
            spit.y += spit.speedY * seconds
        }
        room.spits.removeAll { it.age > StormTuning.SPIT_SECONDS }
        if (isSafe) return
        val foe = room.foes.firstOrNull { foe ->
            foe.alive && room.distance(foe.x, foe.y) < foe.radius + StormTuning.HERO_RADIUS
        }
        val spit = room.spits.firstOrNull { spit ->
            room.distance(spit.x, spit.y) < SPIT_RADIUS + StormTuning.HERO_RADIUS
        }
        val harm = foe?.harm ?: spit?.harm ?: return
        room.spits -= listOfNotNull(spit).toSet()
        safeFor = StormTuning.SAFE_AFTER_HIT
        if (StormIdeaDomain.PETTY in progress.ideas) {
            hitAround(reach = PETTY_REACH, harm = harm * PETTY_HARM)
        }
        if (arms.takesHit()) {
            room.effects += StormEffect.Cushioned
        } else {
            feel((harm - rules.thickness).coerceAtLeast(1f))
        }
    }

    private fun feel(harm: Float) {
        room.effects += StormEffect.Ouch
        room.night = progress.copy(life = progress.life - harm)
        if (progress.life > 0) return
        if (progress.again == 0) {
            page = StormPage.Over
            return
        }
        room.night = progress.copy(
            life = rules.mostLife * HEAL_LIMIT,
            again = progress.again - 1,
        )
        safeFor = StormTuning.SAFE_AFTER_FALL
        dust()
        room.news += StormNews.GotUp
    }

    private fun hitAround(reach: Float, harm: Float) {
        room.puffs += StormPuff(
            weapon = null,
            evolved = false,
            x = room.x,
            y = room.y,
            reach = reach,
            life = 0.35f,
        )
        room.grid.near(x = room.x, y = room.y, reach = reach) { foe, _ ->
            hurt(foe, harm, (foe.x - room.x) * 3, (foe.y - room.y) * 3)
        }
    }

    private fun hurt(foe: StormFoe, harm: Float, pushX: Float, pushY: Float) {
        if (!foe.alive) return
        val rules = rules
        val lucky = dice.chance(rules.luck)
        val done = harm * rules.harm * dice.between(from = 0.9f, to = 1.1f) *
            if (lucky) rules.luckyTimes else 1
        foe.life -= done
        foe.hurtLeft = 0.09f
        foe.pushX += pushX * foe.lightness
        foe.pushY += pushY * foe.lightness
        room.effects += StormEffect.Hit(x = foe.x, y = foe.y, harm = done, lucky = lucky)
        if (!foe.alive) clear(foe)
    }

    private fun clear(foe: StormFoe) {
        room.night = progress.copy(cleared = progress.cleared + 1)
        combo++
        comboLeft = StormTuning.COMBO_SECONDS
        if (combo % StormTuning.COMBO_GIFT == 0) {
            floor.dropGift(x = room.x + dice.between(from = -70f, to = 70f), y = room.y - 90)
            room.news += StormNews.Combo(combo)
        }
        room.effects += StormEffect.Gone(
            x = foe.x,
            y = foe.y,
            company = foe.company,
            boss = foe.boss != null,
        )
        floor.leave(foe)
        val bursting = StormIdeaDomain.LEFTOVERS in progress.ideas && dice.chance(BURST_CHANCE)
        if (bursting) bursts += foe
        foe.boss?.let(::beat)
    }

    // Those who burst take others with them, who can only burst on the next frame.
    private fun burst() {
        val now = bursts.toList()
        bursts.clear()
        for (gone in now) {
            val reach = StormTuning.BURST_REACH * rules.reach
            room.puffs += StormPuff(
                weapon = null,
                evolved = false,
                x = gone.x,
                y = gone.y,
                reach = reach,
                life = 0.35f,
            )
            val harm = StormTuning.burstHarm(progress.seconds)
            room.grid.near(x = gone.x, y = gone.y, reach = reach) { foe, _ ->
                hurt(foe, harm, foe.x - gone.x, foe.y - gone.y)
            }
        }
    }

    private fun beat(boss: StormBossDomain) {
        val wonBefore = progress.won || progress.endless
        room.night = progress.copy(
            beaten = progress.beaten + boss,
            buttons = progress.buttons + StormTuning.BOSS_BUTTONS,
        )
        if (wonBefore || !progress.won) return

        // The sun comes up, and nothing likes it.
        dawnIn = DAWN_BREAKS
        room.spits.clear()
        for (foe in room.foes) {
            if (foe.boss != null || !foe.alive) continue
            foe.life = 0f
            floor.dropCrumb(x = foe.x, y = foe.y, worth = 2)
        }
    }

    private fun open(chest: StormLoot) {
        val roll = dice.roll()
        val more = if (StormIdeaDomain.HOARDER in progress.ideas) 1 else 0
        val count = more + (chest.things ?: when {
            roll < 0.06f -> 5
            roll < 0.38f -> 3
            else -> 1
        })
        val things = List(count) { index ->
            val found = bag.fromChest(progress)

            // One polish or biscuit is a present. A second would be a disappointment.
            val filler = found is StormPickDomain.Polish || found is StormPickDomain.Biscuit
            val thing = if (filler && index > 0) StormPickDomain.Buttons else found
            room.taking(thing)
            thing
        }
        room.night = progress.copy(chests = progress.chests + 1)
        page = StormPage.Chest(things)
    }

    private fun breakDawn(seconds: Float) {
        val left = dawnIn ?: return
        dawnIn = left - seconds
        if (left > seconds) return
        dawnIn = null
        room.night = progress.copy(buttons = progress.buttons + StormTuning.DAWN_BUTTONS)
        page = StormPage.Dawn
    }

    private fun think() {
        val due = StormTuning.ideaTimes.getOrNull(progress.thought)
        if (!hasIdeas || due == null || progress.seconds < due) return
        room.night = progress.copy(thought = progress.thought + 1)
        page = StormPage.Idea(
            dice.shuffle(StormIdeaDomain.entries - progress.ideas).take(StormTuning.PICKS),
        )
    }

    private fun learn() {
        val needed = StormTuning.crumbsFor(progress.level)
        if (progress.crumbs >= needed) {
            room.night = progress.copy(
                crumbs = progress.crumbs - needed,
                level = progress.level + 1,
                owed = progress.owed + 1,
            )
            if (StormIdeaDomain.MAGNETIC in progress.ideas) floor.pullEverything()
        }
        if (progress.owed == 0 || dawnIn != null) return
        room.night = progress.copy(owed = progress.owed - 1)
        page = StormPage.Level(bag.deal(progress))
    }

    // Clears everything in sight, though a boss only flinches.
    private fun dust() {
        room.effects += StormEffect.Whoosh
        room.spits.clear()
        for (foe in room.foes.toList()) {
            if (abs(foe.x - room.x) > 230 || abs(foe.y - room.y) > 450) continue
            val harm = when {
                foe.boss != null -> foe.mostLife * 0.06f
                foe.crowned -> foe.mostLife * 0.4f
                else -> foe.mostLife * 2
            }
            hurt(foe, harm, (foe.x - room.x) * 3, (foe.y - room.y) * 3)
        }
    }
}
