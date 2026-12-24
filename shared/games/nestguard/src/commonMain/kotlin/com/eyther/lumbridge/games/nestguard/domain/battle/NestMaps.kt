package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain

/** Every path and every building spot, in board units. */
object NestMaps {
    fun of(place: PlaceDomain): NestMap = when (place) {
        is PlaceDomain.Level -> of(place.level)
        is PlaceDomain.Stairs -> Stairs
    }

    private fun of(level: LevelDomain): NestMap = when (level) {
        LevelDomain.UNDER_THE_TABLE -> UnderTheTable
        LevelDomain.BEHIND_THE_FRIDGE -> BehindTheFridge
        LevelDomain.ROUND_THE_DRAIN -> RoundTheDrain
        LevelDomain.THE_PILLOW -> ThePillow
        LevelDomain.UNDER_THE_SOFA -> UnderTheSofa
        LevelDomain.BOTH_ENDS_OF_THE_RUG -> BothEndsOfTheRug
        LevelDomain.ROUND_THE_LAMP -> RoundTheLamp
        LevelDomain.THE_RADIATOR -> TheRadiator
        LevelDomain.NO_BULB -> NoBulb
        LevelDomain.TWO_WAYS_UP -> TwoWaysUp
        LevelDomain.ROUND_THE_TRUNK -> RoundTheTrunk
        LevelDomain.THE_PHOTO_BOX -> ThePhotoBox
    }

    private val UnderTheTable = NestMap(
        entrances = listOf(
            entrance(
                73 to -49, 73 to 122, 317 to 122, 317 to 268, 73 to 268, 73 to 414, 268 to 414,
                268 to 502,
            ),
        ),
        spots = spots(
            145 to 74, 105 to 195, 180 to 195, 260 to 195, 135 to 340, 210 to 340, 285 to 340,
            190 to 464,
        ),
    )
    private val BehindTheFridge = NestMap(
        entrances = listOf(
            entrance(
                317 to -49, 317 to 73, 73 to 73, 73 to 219, 297 to 219, 297 to 366, 73 to 366,
                73 to 483, 249 to 483,
            ),
        ),
        spots = spots(
            135 to 144, 235 to 144, 85 to 294, 160 to 294, 235 to 294, 225 to 419, 150 to 419,
            150 to 529,
        ),
    )
    private val RoundTheDrain = NestMap(
        entrances = listOf(
            entrance(73 to -49, 73 to 483, 327 to 483, 327 to 122, 200 to 122, 200 to 317),
        ),
        spots = spots(
            140 to 89, 140 to 164, 265 to 194, 140 to 244, 275 to 269, 120 to 319, 270 to 419,
            140 to 419, 260 to 529,
        ),
    )
    private val ThePillow = NestMap(
        entrances = listOf(
            entrance(
                141 to -49, 141 to 297, 327 to 297, 327 to 141, 44 to 141, 44 to 453,
                258 to 453,
            ),
        ),
        spots = spots(
            95 to 94, 190 to 94, 95 to 217, 190 to 217, 270 to 217, 95 to 294, 110 to 374,
            200 to 374, 115 to 499,
        ),
    )
    private val UnderTheSofa = NestMap(
        entrances = listOf(
            entrance(
                63 to -49, 63 to 83, 327 to 83, 327 to 215, 63 to 215, 63 to 346, 327 to 346,
                327 to 483,
            ),
        ),
        spots = spots(
            140 to 34, 260 to 34, 100 to 150, 175 to 150, 260 to 150, 130 to 280, 245 to 280,
            320 to 280, 270 to 404,
        ),
    )
    private val BothEndsOfTheRug = NestMap(
        entrances = listOf(
            entrance(
                63 to -49, 63 to 132, 195 to 132, 195 to 249, 63 to 249, 63 to 371, 327 to 371,
                327 to 488, 171 to 488,
            ),
            entrance(
                327 to -49, 327 to 132, 195 to 132, 195 to 249, 63 to 249, 63 to 371,
                327 to 371, 327 to 488, 171 to 488,
            ),
        ),
        spots = spots(
            140 to 84, 250 to 84, 245 to 184, 45 to 184, 120 to 194, 135 to 314, 210 to 314,
            175 to 424, 250 to 424, 270 to 534,
        ),
    )
    private val RoundTheLamp = NestMap(
        entrances = listOf(
            listOf(
                way(
                    195 to -49, 195 to 73, 54 to 73, 54 to 278, 195 to 278, 195 to 385,
                    63 to 385, 63 to 492, 288 to 492,
                ),
                way(
                    195 to -49, 195 to 73, 336 to 73, 336 to 278, 195 to 278, 195 to 385,
                    63 to 385, 63 to 492, 288 to 492,
                ),
            ),
        ),
        spots = spots(
            260 to 121, 135 to 121, 130 to 229, 260 to 229, 45 to 329, 120 to 329, 245 to 329,
            320 to 329, 140 to 436, 215 to 436,
        ),
    )
    private val TheRadiator = NestMap(
        entrances = listOf(
            entrance(54 to -49, 54 to 258, 336 to 258, 336 to 488, 83 to 488),
            entrance(
                336 to -49, 336 to 112, 151 to 112, 151 to 380, 336 to 380, 336 to 488,
                83 to 488,
            ),
        ),
        spots = spots(
            105 to 119, 260 to 64, 105 to 190, 200 to 190, 280 to 190, 105 to 304, 205 to 304,
            280 to 334, 180 to 434, 260 to 434,
        ),
    )
    private val NoBulb = NestMap(
        entrances = listOf(
            entrance(
                195 to -49, 195 to 83, 54 to 83, 54 to 219, 336 to 219, 336 to 351, 132 to 351,
                132 to 483, 307 to 483,
            ),
        ),
        spots = spots(
            115 to 34, 120 to 154, 195 to 154, 120 to 285, 195 to 285, 270 to 285, 85 to 412,
            200 to 412, 275 to 412, 200 to 529,
        ),
    )
    private val TwoWaysUp = NestMap(
        entrances = listOf(
            entrance(
                336 to -49, 336 to 180, 54 to 180, 54 to 312, 336 to 312, 336 to 439,
                93 to 439,
            ),
            entrance(
                -54 to 54, 200 to 54, 200 to 180, 54 to 180, 54 to 312, 336 to 312, 336 to 439,
                93 to 439,
            ),
        ),
        spots = spots(
            250 to 49, 130 to 124, 55 to 124, 260 to 124, 200 to 240, 125 to 240, 280 to 240,
            115 to 359, 190 to 374, 265 to 374, 270 to 489,
        ),
    )
    private val RoundTheTrunk = NestMap(
        entrances = listOf(
            listOf(
                way(
                    54 to -49, 54 to 93, 195 to 93, 195 to 200, 54 to 200, 54 to 395, 195 to 395,
                    195 to 502,
                ),
                way(
                    54 to -49, 54 to 93, 195 to 93, 195 to 200, 336 to 200, 336 to 395,
                    195 to 395, 195 to 502,
                ),
            ),
            listOf(
                way(
                    336 to -49, 336 to 93, 195 to 93, 195 to 200, 336 to 200, 336 to 395,
                    195 to 395, 195 to 502,
                ),
                way(
                    336 to -49, 336 to 93, 195 to 93, 195 to 200, 54 to 200, 54 to 395,
                    195 to 395, 195 to 502,
                ),
            ),
        ),
        spots = spots(
            135 to 44, 255 to 44, 120 to 147, 270 to 147, 345 to 147, 130 to 249, 260 to 249,
            130 to 349, 260 to 349, 130 to 444, 270 to 444,
        ),
    )
    private val ThePhotoBox = NestMap(
        entrances = listOf(
            entrance(
                54 to -49, 54 to 180, 195 to 180, 195 to 63, 336 to 63, 336 to 307, 54 to 307,
                54 to 434, 249 to 434,
            ),
        ),
        spots = spots(
            140 to 39, 125 to 119, 265 to 119, 45 to 247, 120 to 247, 265 to 247, 275 to 357,
            350 to 357, 125 to 374, 200 to 357, 120 to 484, 195 to 484,
        ),
    )
    private val Stairs = NestMap(
        entrances = listOf(
            entrance(
                54 to -49, 54 to 93, 336 to 93, 336 to 224, 54 to 224, 54 to 356, 336 to 356,
                336 to 483, 122 to 483,
            ),
            entrance(
                336 to -49, 336 to 224, 54 to 224, 54 to 356, 336 to 356, 336 to 483,
                122 to 483,
            ),
        ),
        spots = spots(
            135 to 44, 290 to 44, 50 to 139, 120 to 160, 195 to 160, 270 to 160, 120 to 291,
            210 to 291, 290 to 274, 115 to 409, 190 to 409, 265 to 419,
        ),
    )

    private fun entrance(vararg corners: Pair<Int, Int>): List<NestRoute> = listOf(way(*corners))

    private fun way(vararg corners: Pair<Int, Int>) = NestRoute(spots(*corners))

    private fun spots(vararg places: Pair<Int, Int>): List<BoardSpot> =
        places.map { (x, y) -> BoardSpot(x = x.toFloat(), y = y.toFloat()) }
}
