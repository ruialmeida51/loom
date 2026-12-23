package com.eyther.lumbridge.games.quietcolours.domain.usecase

import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureTitleDomain
import com.eyther.lumbridge.games.quietcolours.domain.pattern.BloomPattern
import com.eyther.lumbridge.games.quietcolours.domain.pattern.ButtonsPattern
import com.eyther.lumbridge.games.quietcolours.domain.pattern.Dice
import com.eyther.lumbridge.games.quietcolours.domain.pattern.GardenPattern
import com.eyther.lumbridge.games.quietcolours.domain.pattern.PatternMaker
import com.eyther.lumbridge.games.quietcolours.domain.pattern.PatternPalettes
import com.eyther.lumbridge.games.quietcolours.domain.pattern.ScalesPattern
import com.eyther.lumbridge.games.quietcolours.domain.pattern.TilesPattern

/** Makes pattern number so and so. A number always makes the same one, so there is no last page. */
class GetPatternUseCase {

    private class Kind(val maker: PatternMaker, val titles: List<PictureTitleDomain>)

    operator fun invoke(number: Int): PictureDomain {
        // Neighbouring numbers get different kinds, and the order changes every five.
        val kind = kinds[(number * 2 + number / 5) % kinds.size]
        val palette = PatternPalettes[(number * 3 + number / 8) % PatternPalettes.size]
        val title = Dice(seed = number * 7919).pick(kind.titles)
        val pieces = kind.maker.make(Dice(seed = number * 104_729))
        // A pattern may leave colours out, and the numbers should not skip any.
        val used = pieces.map { it.colour }.distinct().sorted()

        return PictureDomain(
            id = idOf(number),
            title = title,
            palette = used.map { palette[it - 1] },
            pieces = pieces.map { it.copy(colour = used.indexOf(it.colour) + 1) },
        )
    }

    companion object {
        private const val ID_PREFIX = "pattern-"

        fun idOf(number: Int): String = "$ID_PREFIX$number"

        /** Null for a picture that was drawn by hand. */
        fun numberOf(id: String): Int? =
            if (id.startsWith(ID_PREFIX)) id.removePrefix(ID_PREFIX).toInt() else null

        private val kinds = listOf(
            Kind(
                maker = BloomPattern,
                titles = listOf(
                    PictureTitleDomain.CEILING,
                    PictureTitleDomain.CALM_EXPLOSION,
                    PictureTitleDomain.BIG_PLATE,
                    PictureTitleDomain.DOILY,
                ),
            ),
            Kind(
                maker = TilesPattern,
                titles = listOf(
                    PictureTitleDomain.KITCHEN_FLOOR,
                    PictureTitleDomain.BATHROOM,
                    PictureTitleDomain.GOOD_TILES,
                    PictureTitleDomain.STAIRWELL,
                ),
            ),
            Kind(
                maker = ScalesPattern,
                titles = listOf(
                    PictureTitleDomain.DRAGON,
                    PictureTitleDomain.WALLPAPER,
                    PictureTitleDomain.CARDIGAN,
                    PictureTitleDomain.ROOF_TILES,
                ),
            ),
            Kind(
                maker = GardenPattern,
                titles = listOf(
                    PictureTitleDomain.BEHIND_THE_SHED,
                    PictureTitleDomain.WEEDS,
                    PictureTitleDomain.NOBODY_MOWS,
                    PictureTitleDomain.MOON_GARDEN,
                ),
            ),
            Kind(
                maker = ButtonsPattern,
                titles = listOf(
                    PictureTitleDomain.BUTTON_TIN,
                    PictureTitleDomain.POND,
                    PictureTitleDomain.MICROSCOPE,
                    PictureTitleDomain.TOO_MANY_PLATES,
                ),
            ),
        )
    }
}
