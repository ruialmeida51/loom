package com.eyther.lumbridge.games.catrunner.domain.model

/** @param goals what each level asks for. */
enum class MissionKindDomain(val goals: List<Int>) {
    FAR(listOf(300, 600, 1_000, 1_500, 2_200, 3_000)),
    SMASH(listOf(8, 20, 35, 55, 80, 120)),
    FISH(listOf(80, 180, 320, 500, 750, 1_100)),
    CLOSE(listOf(2, 5, 9, 14, 20, 30)),

    // Counted over every run there ever was.
    PIGEONS(listOf(3, 10, 25, 50, 90, 150)),
    COMBO(listOf(6, 12, 20, 30, 45, 60)),

    // How often the fishmonger gives up.
    ESCAPE(listOf(1, 2, 3, 4, 5, 6)),
}
