package com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain

/**
 * @param buttons all that the night brought in.
 * @param found what this person can use from now on because of it.
 */
data class StormEnd(
    val buttons: Int,
    val record: Boolean,
    val found: List<StormFindDomain>,
)
