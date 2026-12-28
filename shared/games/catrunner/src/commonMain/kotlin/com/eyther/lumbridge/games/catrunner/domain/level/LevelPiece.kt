package com.eyther.lumbridge.games.catrunner.domain.level

/**
 * A short stretch of roofs, drawn as text. One letter is one beat, so a piece asks for the same
 * presses at the same moments at any speed.
 *
 * On the way: `#` the top of a house, `/` one step up and `\\` one down, `A` an awning.
 * Above it: `=` a ledge, `-` loose planks and `^` an awning in the air. `f` a fish, `G` a secret,
 * `c` a cactus, `h` a chimney, `w` washing, `t` a crate, `p` a pigeon, `b` something to knock off,
 * `o` a power, and `1` to `5` a sign.
 *
 * @param rows from the highest to the lowest. All begin with the house the cat comes from.
 * @param tall it is drawn like a view from the side: a house or a ledge is as high as the row its
 * letter is on. Otherwise the roofs are on the lowest row, go up and down by their letters, and
 * everything above is counted from the roof below it.
 */
internal data class LevelPiece(val rows: List<String>, val tall: Boolean) {
    val beats: Int = rows.maxOf(String::length)

    // The row the cat comes in on.
    val start: Int = rows.indexOfFirst { row -> row.startsWith(HOUSE) }

    operator fun get(row: Int, beat: Int): Char = rows[row].getOrElse(beat) { NOTHING }

    /** The row of the roof at [beat]. Null over a gap. */
    fun roofAt(beat: Int): Int? = rows.indices.firstOrNull { row -> this[row, beat] in ROOFS }

    companion object {
        const val HOUSE = '#'
        const val UP = '/'
        const val DOWN = '\\'
        const val AWNING = 'A'
        const val NOTHING = ' '
        const val ROOFS = "#/\\A"
        const val LEDGES = "=-^"
    }
}

internal fun flat(drawing: String) =
    LevelPiece(rows = drawing.trimIndent().lines(), tall = false)

internal fun tall(drawing: String) =
    LevelPiece(rows = drawing.trimIndent().lines(), tall = true)
