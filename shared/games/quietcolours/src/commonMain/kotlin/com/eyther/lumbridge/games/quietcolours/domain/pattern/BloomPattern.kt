package com.eyther.lumbridge.games.quietcolours.domain.pattern

// One enormous flower, smaller ones above and below, and a quarter of one in every corner.
internal val BloomPattern = PatternMaker { dice ->
    val petals = dice.pick(listOf(8, 10, 12))
    val corners = listOf(0.0 to 0.0, 360.0 to 0.0, 0.0 to 640.0, 360.0 to 640.0)

    buildList {
        add(groundPiece())
        corners.forEach { (x, y) ->
            addAll(PatternWheel(dice.forPart(1), x, y, radius = 128.0, petals = petals).make())
        }
        listOf(70.0, 570.0).forEach { y ->
            addAll(PatternWheel(dice.forPart(2), 180.0, y, radius = 46.0, petals = 8).make())
        }
        addAll(PatternWheel(dice, 180.0, 320.0, radius = 178.0, petals = petals).make())
    }
}
