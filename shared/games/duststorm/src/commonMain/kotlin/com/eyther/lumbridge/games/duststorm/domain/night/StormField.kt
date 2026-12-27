package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import kotlin.math.hypot

/** Everything in the room, for the parts of the night that change it. */
internal class StormField(
    private val upgrades: Map<StormUpgradeDomain, Int>,
    var night: StormNightDomain,
) {
    var x = 0f
    var y = 0f
    var way = StormWay.Still

    // Where the hero looks, in radians. It stays when they stop.
    var facing = 0f
    val foes = mutableListOf<StormFoe>()
    val shots = mutableListOf<StormShot>()
    val spits = mutableListOf<StormSpit>()
    val puffs = mutableListOf<StormPuff>()
    val pools = mutableListOf<StormPool>()
    val robots = mutableListOf<StormRobot>()
    val crumbs = mutableListOf<StormCrumb>()
    val loot = mutableListOf<StormLoot>()
    val boxes = mutableListOf<StormBox>()
    val effects = mutableListOf<StormEffect>()
    val news = mutableListOf<StormNews>()
    val grid = StormGrid()
    var ducks = emptyList<StormDuck>()

    // Where the lighthouse points, in radians.
    var beam = 0f

    // How many hits the cushions can still take.
    var cushions = 0

    // How long nobody moves but the hero.
    var stoppedFor = 0f

    // How long the hero breathes fire.
    var fireFor = 0f

    val minutes: Float get() = night.seconds / 60
    val rules: StormRules
        get() = StormRules(upgrades = upgrades, night = night, still = way == StormWay.Still)

    fun distance(x: Float, y: Float): Float = hypot(x - this.x, y - this.y)

    fun taking(pick: StormPickDomain) {
        night = night.taking(pick = pick, upgrades = upgrades)
    }

    fun heal(life: Float) {
        night = night.copy(life = (night.life + life).coerceAtMost(rules.mostLife))
    }
}
