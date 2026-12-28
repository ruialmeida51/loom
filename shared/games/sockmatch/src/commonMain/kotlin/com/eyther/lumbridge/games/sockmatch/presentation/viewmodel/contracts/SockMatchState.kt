package com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain

/**
 * @param ready false until the save has been read.
 * @param wash the pile on the board, finished or not. Null before one is opened.
 * @param deal how many piles were laid out, so that the board knows a new one.
 */
data class SockMatchState(
    val ready: Boolean = false,
    val progress: SockProgressDomain = SockProgressDomain(),
    val wash: WashDomain? = null,
    val deal: Int = 0,
    val notice: SockNotice? = null,
)
