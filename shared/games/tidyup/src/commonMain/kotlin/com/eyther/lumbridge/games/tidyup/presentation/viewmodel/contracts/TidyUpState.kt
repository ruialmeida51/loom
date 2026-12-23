package com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain

/**
 * @param ready false until the save has been read.
 * @param cupboard the one in front of you, finished or not. Null before one is opened.
 * @param comparing it is finished and shows how it was before.
 */
data class TidyUpState(
    val ready: Boolean = false,
    val progress: TidyProgressDomain = TidyProgressDomain(),
    val cupboard: CupboardDomain? = null,
    val onWall: Boolean = false,
    val comparing: Boolean = false,
    val notice: TidyNotice? = null,
)
