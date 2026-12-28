package com.eyther.lumbridge.games.buttonbox.domain.model

import com.eyther.lumbridge.games.buttonbox.domain.BoxTuning

/**
 * One person's sewing box.
 *
 * @param drawer the next one to open, from 1.
 * @param spools the most earned in each finished drawer.
 * @param best the most points in the bottomless box.
 * @param round the drawer that is open, to carry on with.
 * @param bottomless the endless box, to carry on with.
 */
data class BoxSaveDomain(
    val drawer: Int = 1,
    val spools: Map<Int, Int> = emptyMap(),
    val best: Int = 0,
    val round: BoxRoundDomain? = null,
    val bottomless: BoxRoundDomain? = null,
) {
    val keepsakes: List<KeepsakeDomain>
        get() = KeepsakeDomain.entries.take((drawer - 1) / BoxTuning.DRAWERS_PER_KEEPSAKE)

    val shop: List<ShopPieceDomain>
        get() = ShopPieceDomain.entries.take(drawer - 1)

    // A room opens as soon as the next thing to come back belongs in it.
    val rooms: List<RoomDomain>
        get() = ShopPieceDomain.entries.take(drawer).map { it.room }.distinct()

    /**
     * With [played] as it lies now. A finished drawer closes, and the next one waits. One that ran
     * out of swaps opens afresh.
     */
    fun after(played: BoxRoundDomain): BoxSaveDomain {
        val number = played.drawer?.number
        return when {
            number == null -> copy(bottomless = played, best = maxOf(best, played.points))
            played.ranOut -> copy(round = null)
            !played.finished -> copy(round = played)
            else -> copy(
                drawer = maxOf(drawer, number + 1),
                spools = spools + (number to maxOf(played.spools, spools[number] ?: 0)),
                round = null,
            )
        }
    }
}
