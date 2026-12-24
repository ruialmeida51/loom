package com.eyther.lumbridge.games.nestguard.domain.model

/**
 * Everything that wants the biscuits.
 *
 * @param flying goes over whatever stands in the way.
 * @param armoured shrugs off spines and brooms.
 * @param hiding cannot be aimed at in the dark.
 */
enum class DustDomain(
    val boss: Boolean = false,
    val flying: Boolean = false,
    val armoured: Boolean = false,
    val hiding: Boolean = false,
) {
    BUNNY,
    CRUMB,
    SOCK,
    BUNDLE,
    CLUMP(armoured = true),
    MOTH(flying = true),
    NURSE,
    SNEAK(hiding = true),
    BIG_BUN(boss = true),
    LEFT_SOCK(boss = true),
    DUKE(boss = true),
}
