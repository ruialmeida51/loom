package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain

/**
 * A tool going off.
 *
 * @param cells everything it reaches, itself included.
 * @param target where a needle flies to.
 */
data class BoxBlast(
    val at: BoxCellDomain,
    val tool: BoxToolDomain,
    val cells: Set<BoxCellDomain>,
    val target: BoxCellDomain? = null,
)
