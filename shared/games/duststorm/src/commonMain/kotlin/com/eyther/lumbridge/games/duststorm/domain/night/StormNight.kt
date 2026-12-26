package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.StormWeaponTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlin.math.abs
import kotlin.math.hypot

private const val DAWN_BREAKS = 2.2f
private const val LOOT_LASTS = 60f
private const val LOOT_REACH = 30f
private const val HEAL_LIMIT = 0.5f

/**
 * One night, without a screen. The hero walks where they are told, and everything else happens by
 * itself in [onFrame].
 *
 * @param weapons those that can turn up tonight.
 */
class StormNight(
    start: StormNightDomain,
    private val upgrades: Map<StormUpgradeDomain, Int>,
    weapons: List<StormWeaponDomain>,
    private val dice: Dice,
) {
    private val room = StormField()
    private val crowd = StormCrowd(field = room, dice = dice)
    private val arms = StormArms(field = room, dice = dice, onHurt = ::hurt)
    private val bag = StormBag(weapons = weapons, dice = dice)
    private var safeFor = 1.5f
    private var comboLeft = 0f
    private var crownIn = crownWait(start)
    private var giftIn = StormTuning.FIRST_GIFT
    private var dawnIn: Float? = null
    private var company = StormTuning.company(seconds = start.seconds, roll = 0f)

    var progress = start
        private set
    var page: StormPage = StormPage.Walking
        private set
    var combo = 0
        private set
    var walking = StormWay.Still
        private set

    val rules: StormRules get() = StormRules(upgrades = upgrades, night = progress)
    val x: Float get() = room.x
    val y: Float get() = room.y
    val foes: List<StormFoe> get() = room.foes
    val shots: List<StormShot> get() = room.shots
    val puffs: List<StormPuff> get() = room.puffs
    val crumbs: List<StormCrumb> get() = room.crumbs
    val loot: List<StormLoot> get() = room.loot
    val ducks: List<StormDuck> get() = room.ducks
    val beam: Float get() = room.beam
    val isSafe: Boolean get() = safeFor > 0

    // From 0 to 1 while the sun comes up.
    val sunrise: Float get() = dawnIn?.let { 1 - it / DAWN_BREAKS } ?: 0f

    // How far the lamplight goes, or null without it.
    val lightReach: Float?
        get() = progress.weapons[StormWeaponDomain.LIGHT]?.let { arm ->
            StormWeaponTuning.reach(StormWeaponDomain.LIGHT, arm) * rules.reach
        }

    init {
        if (start.seconds == 0f) room.news += StormNews.BulbGone
    }

    /**
     * As it can be carried on later. A level that is still to be chosen for is asked again, and
     * once the sun has come up it does not come up twice.
     */
    fun kept(): StormNightDomain = progress.copy(
        owed = progress.owed + if (page is StormPage.Level) 1 else 0,
        endless = progress.endless || StormBossDomain.DUKE in progress.beaten,
    )

    fun takeEffects(): List<StormEffect> = room.effects.toList().also { room.effects.clear() }

    fun takeNews(): List<StormNews> = room.news.toList().also { room.news.clear() }

    fun onFrame(seconds: Float, way: StormWay) {
        if (page != StormPage.Walking) return
        val rules = rules
        walking = way
        safeFor -= seconds
        comboLeft -= seconds
        if (comboLeft <= 0) combo = 0
        room.x += way.x * rules.walk * seconds
        room.y += way.y * rules.walk * seconds
        progress = progress.copy(
            seconds = progress.seconds + seconds,
            life = (progress.life + rules.healing * seconds).coerceAtMost(rules.mostLife),
        )
        if (dawnIn == null) bringIn(seconds)
        room.grid.fill(room.foes)
        crowd.walk(night = progress, rules = rules, way = way, seconds = seconds)
        touchFoes()
        if (page != StormPage.Walking) return
        arms.fire(night = progress, rules = rules, seconds = seconds)
        arms.flyShots(seconds)
        for (puff in room.puffs) puff.age += seconds
        room.puffs.removeAll { it.age >= it.life }
        room.foes.removeAll { !it.alive }
        gatherCrumbs(rules = rules, seconds = seconds)
        gatherLoot(seconds)
        if (page == StormPage.Walking) breakDawn(seconds)
        if (page == StormPage.Walking) learn()
    }

    /** Two fingers can choose at once, but a level gives one thing. */
    fun onPick(pick: StormPickDomain) {
        if (page !is StormPage.Level) return
        progress = progress.taking(pick = pick, upgrades = upgrades)
        walkOn()
    }

    fun onSwapPicks() {
        if (progress.swaps == 0 || page !is StormPage.Level) return
        progress = progress.copy(swaps = progress.swaps - 1)
        page = StormPage.Level(bag.deal(progress))
    }

    fun onSkip() {
        if (page !is StormPage.Level) return
        progress = progress.copy(buttons = progress.buttons + StormTuning.SKIP_BUTTONS)
        walkOn()
    }

    fun walkOn() {
        page = StormPage.Walking
        safeFor = maxOf(safeFor, 0.8f)
    }

    /** Closes the curtains: the night goes on for as long as the hero does. */
    fun onNoDawn() {
        if (page != StormPage.Dawn) return
        progress = progress.copy(endless = true)
        crownIn = 12f
        room.news += StormNews.NoDawn
        walkOn()
    }

    /** Stops the night for good, with everything it brought in. */
    fun onEnded() {
        page = StormPage.Over
    }

    private fun bringIn(seconds: Float) {
        crowd.fillUp(night = progress, seconds = seconds)
        crownIn -= seconds
        if (crownIn <= 0) {
            crownIn = crownWait(progress)
            val late = ((progress.seconds / 60 - 8) / 3).toInt().coerceAtLeast(0)
            repeat(if (progress.endless) 1 + late else 1) { crowd.add(progress, crowned = true) }
            room.news += StormNews.Crowned
        }
        giftIn -= seconds
        if (giftIn <= 0) {
            giftIn = StormTuning.GIFT_SECONDS
            val side = if (dice.chance(0.5f)) -1 else 1
            dropGift(
                x = room.x + side * dice.between(from = 110f, to = 180f),
                y = room.y + dice.between(from = -210f, to = 210f),
            )
        }
        val next = StormTuning.company(seconds = progress.seconds, roll = 0f)
        if (next != company && progress.seconds < StormTuning.DAWN) {
            company = next
            room.news += StormNews.NewCompany(next)
        }
        bringBoss()
    }

    private fun bringBoss() {
        val met = progress.bosses
        val due = StormTuning.bossTimes.getOrNull(met)
            ?: (StormTuning.DAWN + (met - StormTuning.bossTimes.size + 1) * 120)
        if (progress.seconds < due) return
        val boss = StormBossDomain.entries.getOrNull(met) ?: dice.pick(StormBossDomain.entries)
        progress = progress.copy(bosses = met + 1)
        crowd.addBoss(night = progress, boss = boss)
        room.news += StormNews.BossAwake(boss)
    }

    private fun touchFoes() {
        if (isSafe) return
        val foe = room.foes.firstOrNull { foe ->
            foe.alive && hypot(foe.x - room.x, foe.y - room.y) <
                foe.radius + StormTuning.HERO_RADIUS
        } ?: return
        safeFor = StormTuning.SAFE_AFTER_HIT
        room.effects += StormEffect.Ouch
        progress = progress.copy(life = progress.life - foe.harm)
        if (progress.life > 0) return
        if (progress.again == 0) {
            page = StormPage.Over
            return
        }
        progress = progress.copy(
            life = rules.mostLife * HEAL_LIMIT,
            again = progress.again - 1,
        )
        safeFor = StormTuning.SAFE_AFTER_FALL
        dust()
        room.news += StormNews.GotUp
    }

    private fun hurt(foe: StormFoe, harm: Float, pushX: Float, pushY: Float) {
        if (!foe.alive) return
        val rules = rules
        val lucky = dice.chance(rules.luck)
        val done = harm * rules.harm * dice.between(from = 0.9f, to = 1.1f) * if (lucky) 2 else 1
        foe.life -= done
        foe.hurtLeft = 0.09f
        foe.pushX += pushX * foe.lightness
        foe.pushY += pushY * foe.lightness
        room.effects += StormEffect.Hit(x = foe.x, y = foe.y, harm = done, lucky = lucky)
        if (!foe.alive) clear(foe)
    }

    private fun clear(foe: StormFoe) {
        progress = progress.copy(cleared = progress.cleared + 1)
        combo++
        comboLeft = StormTuning.COMBO_SECONDS
        if (combo % StormTuning.COMBO_GIFT == 0) {
            dropGift(x = room.x + dice.between(from = -70f, to = 70f), y = room.y - 90)
            room.news += StormNews.Combo(combo)
        }
        room.effects += StormEffect.Gone(
            x = foe.x,
            y = foe.y,
            company = foe.company,
            boss = foe.boss != null,
        )
        val worth = when {
            foe.boss != null -> 30
            foe.crowned -> StormTuning.crumbs(foe.kind) * 8
            else -> StormTuning.crumbs(foe.kind)
        }
        dropCrumb(
            x = foe.x,
            y = foe.y,
            worth = worth * StormTuning.crumbWorth(progress.seconds),
        )
        if (dice.chance(StormTuning.BUTTON_CHANCE)) {
            room.loot += StormLoot(loot = StormLootDomain.BUTTON, x = foe.x + 8, y = foe.y)
        }
        if (foe.crowned || foe.boss != null) {
            room.loot += StormLoot(
                loot = StormLootDomain.CHEST,
                x = foe.x,
                y = foe.y,
                things = if (foe.boss == null) null else 5,
            )
        }
        foe.boss?.let(::beat)
    }

    private fun beat(boss: StormBossDomain) {
        progress = progress.copy(
            beaten = progress.beaten + boss,
            buttons = progress.buttons + StormTuning.BOSS_BUTTONS,
        )
        if (boss != StormBossDomain.DUKE || progress.endless) return
        // The sun comes up, and nothing likes it.
        dawnIn = DAWN_BREAKS
        for (foe in room.foes) {
            if (foe.boss != null || !foe.alive) continue
            foe.life = 0f
            dropCrumb(x = foe.x, y = foe.y, worth = 2)
        }
    }

    private fun dropCrumb(x: Float, y: Float, worth: Int) {
        if (room.crumbs.size < StormTuning.MOST_CRUMBS) {
            room.crumbs += StormCrumb(x = x, y = y, worth = worth)
        } else {
            dice.pick(room.crumbs).worth += worth
        }
    }

    private fun dropGift(x: Float, y: Float) {
        val roll = dice.roll()
        val gift = when {
            roll < 0.42f -> StormLootDomain.BISCUIT
            roll < 0.71f -> StormLootDomain.MAGNET
            else -> StormLootDomain.DUSTER
        }
        room.loot += StormLoot(loot = gift, x = x, y = y)
    }

    private fun gatherCrumbs(rules: StormRules, seconds: Float) {
        var gained = 0
        for (crumb in room.crumbs) {
            val across = room.x - crumb.x
            val down = room.y - crumb.y
            val distance = hypot(across, down)
            if (crumb.pulled == 0f && distance >= rules.pickUp) continue
            crumb.pulled += seconds
            val step = (190 + crumb.pulled * 700) * seconds
            if (distance < step + 12) {
                gained += crumb.worth
                crumb.taken = true
            } else {
                crumb.x += across / distance * step
                crumb.y += down / distance * step
            }
        }
        if (gained == 0) return
        room.crumbs.removeAll { it.taken }
        progress = progress.copy(crumbs = progress.crumbs + gained * rules.crumbWorth)
    }

    private fun gatherLoot(seconds: Float) {
        val reached = mutableListOf<StormLoot>()
        for (loot in room.loot) {
            loot.age += seconds
            if (hypot(loot.x - room.x, loot.y - room.y) < LOOT_REACH) reached += loot
        }
        room.loot.removeAll { loot ->
            loot in reached || (loot.loot != StormLootDomain.CHEST && loot.age > LOOT_LASTS)
        }
        reached.forEach(::take)
    }

    private fun take(loot: StormLoot) {
        when (loot.loot) {
            StormLootDomain.BUTTON -> {
                progress = progress.copy(buttons = progress.buttons + 1)
                room.effects += StormEffect.FoundButton(x = loot.x, y = loot.y)
            }
            StormLootDomain.BISCUIT -> {
                progress = progress.copy(
                    life = (progress.life + StormTuning.BISCUIT_LIFE).coerceAtMost(rules.mostLife),
                )
                room.effects += StormEffect.Healed(StormTuning.BISCUIT_LIFE)
            }
            StormLootDomain.MAGNET -> {
                for (crumb in room.crumbs) crumb.pulled = 0.4f
                room.news += StormNews.Magnet
            }
            StormLootDomain.DUSTER -> {
                dust()
                room.news += StormNews.Duster
            }
            StormLootDomain.CHEST -> openChest(loot)
        }
    }

    private fun openChest(chest: StormLoot) {
        val roll = dice.roll()
        val count = chest.things ?: when {
            roll < 0.06f -> 5
            roll < 0.38f -> 3
            else -> 1
        }
        val things = List(count) { index ->
            val found = bag.fromChest(progress)
            // One polish or biscuit is a present. A second would be a disappointment.
            val filler = found is StormPickDomain.Polish || found is StormPickDomain.Biscuit
            val thing = if (filler && index > 0) StormPickDomain.Buttons else found
            progress = progress.taking(pick = thing, upgrades = upgrades)
            thing
        }
        progress = progress.copy(chests = progress.chests + 1)
        page = StormPage.Chest(things)
    }

    private fun breakDawn(seconds: Float) {
        val left = dawnIn ?: return
        dawnIn = left - seconds
        if (left > seconds) return
        dawnIn = null
        progress = progress.copy(buttons = progress.buttons + StormTuning.DAWN_BUTTONS)
        page = StormPage.Dawn
    }

    private fun learn() {
        val needed = StormTuning.crumbsFor(progress.level)
        if (progress.crumbs >= needed) {
            progress = progress.copy(
                crumbs = progress.crumbs - needed,
                level = progress.level + 1,
                owed = progress.owed + 1,
            )
        }
        if (progress.owed == 0 || dawnIn != null) return
        progress = progress.copy(owed = progress.owed - 1)
        page = StormPage.Level(bag.deal(progress))
    }

    // Clears everything in sight, though a boss only flinches.
    private fun dust() {
        room.effects += StormEffect.Whoosh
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

    private fun crownWait(night: StormNightDomain): Float =
        if (night.endless) StormTuning.CROWN_SECONDS_ENDLESS else StormTuning.CROWN_SECONDS
}
