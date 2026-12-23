package com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import com.eyther.lumbridge.games.shedwar.domain.model.WarDomain

/**
 * @param war the one on screen or left standing. Null before the first.
 * @param result null until one of the sheds has fallen.
 */
data class ShedState(
    val loading: Boolean = true,
    val record: ShedRecordDomain = ShedRecordDomain(),
    val war: WarDomain? = null,
    val glance: WarGlance? = null,
    val result: WarResult? = null,
    val speed: Int = 1,
) {
    val underWay: Boolean get() = war != null && result == null
}
