package com.eyther.lumbridge.games.duststorm.domain.night

/** Everything in the room, for the parts of the night that change it. */
internal class StormField {
    var x = 0f
    var y = 0f
    val foes = mutableListOf<StormFoe>()
    val shots = mutableListOf<StormShot>()
    val puffs = mutableListOf<StormPuff>()
    val crumbs = mutableListOf<StormCrumb>()
    val loot = mutableListOf<StormLoot>()
    val effects = mutableListOf<StormEffect>()
    val news = mutableListOf<StormNews>()
    val grid = StormGrid()
    var ducks = emptyList<StormDuck>()

    // Where the lighthouse points, in radians.
    var beam = 0f
}
