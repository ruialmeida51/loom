package com.eyther.lumbridge.games.quietcolours.domain.model

/** The pieces someone has coloured, in the order they did it, so the picture can be replayed. */
data class PaintingProgressDomain(val painted: List<Int> = emptyList())
