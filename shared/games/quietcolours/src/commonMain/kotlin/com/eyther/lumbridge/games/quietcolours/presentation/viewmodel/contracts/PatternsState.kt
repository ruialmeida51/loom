package com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain

/** @param paintings Empty while a page is being made. */
data class PatternsState(
    val page: Int = 0,
    val paintings: List<PaintingDomain> = emptyList(),
) {
    val canGoBack: Boolean = page > 0
}
