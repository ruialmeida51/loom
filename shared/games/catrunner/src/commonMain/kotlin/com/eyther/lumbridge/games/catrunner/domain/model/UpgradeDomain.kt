package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * What fish buy for good, one level at a time.
 *
 * @param prices what each level costs.
 * @param first what there is without any, and [each] is what a level adds to that.
 */
enum class UpgradeDomain(val prices: List<Int>, private val first: Float, private val each: Float) {
    // How many seconds a magnet lasts.
    MAGNET(prices = listOf(150, 400, 900), first = 8f, each = 2f),

    // How many seconds springs last.
    SPRINGS(prices = listOf(150, 400, 900), first = 8f, each = 2f),

    // How many seconds the fishmonger stays close after a mistake.
    HEAD_START(prices = listOf(250, 600, 1_300), first = 4.5f, each = -0.7f),

    // How many fish in a hundred come on top.
    POCKETS(prices = listOf(300, 800, 1_600), first = 0f, each = 10f),

    // Every level starts in one.
    BUBBLE(prices = listOf(1_500), first = 0f, each = 1f),
    ;

    fun at(level: Int): Float = first + each * level
}
