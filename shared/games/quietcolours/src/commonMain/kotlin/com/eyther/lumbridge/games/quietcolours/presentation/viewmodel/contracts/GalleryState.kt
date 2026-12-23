package com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.quietcolours.domain.model.GalleryDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain

/** @param sample One pattern, coloured in, to show what the never-ending ones look like. */
data class GalleryState(
    val gallery: GalleryDomain? = null,
    val sample: PaintingDomain? = null,
)
