package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * What fish buy for good, one level at a time.
 *
 * @param power the one that lasts longer. Null for the head start.
 * @param prices what each level costs.
 */
enum class UpgradeDomain(val power: PowerDomain?, val prices: List<Int>) {
    MAGNET(power = PowerDomain.MAGNET, prices = listOf(120, 400, 1_100, 2_800, 6_500)),
    SHIELD(power = PowerDomain.SHIELD, prices = listOf(180, 550, 1_400, 3_400, 7_500)),
    SPRINGS(power = PowerDomain.SPRINGS, prices = listOf(150, 450, 1_200, 3_000, 7_000)),
    DASH(power = PowerDomain.DASH, prices = listOf(220, 700, 1_800, 4_200, 9_000)),
    HEAD_START(power = null, prices = listOf(300, 1_000, 3_200, 8_000)),
}
