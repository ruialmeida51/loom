package com.eyther.lumbridge.features.shopping.presentation.model

/**
 * The drags of one list that the server has yet to answer.
 *
 * @param positions Where the dragged rows show meanwhile, by row id.
 * @param confirmed Where they go back to if nothing more is saved.
 */
internal data class PendingReorderUi(
    val waiting: Int = 0,
    val positions: Map<String, Long> = emptyMap(),
    val confirmed: Map<String, Long> = emptyMap(),
) {
    /** What an earlier drag still waits on stays, so [from] only adds rows it did not touch. */
    fun dragged(from: Map<String, Long>, to: Map<String, Long>): PendingReorderUi =
        copy(
            waiting = waiting + 1,
            positions = positions + to,
            confirmed = from + confirmed,
        )

    fun answered(confirmed: Map<String, Long>): PendingReorderUi =
        copy(
            waiting = waiting - 1,
            confirmed = this.confirmed + confirmed,
        )
}
