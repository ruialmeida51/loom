package com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain

/**
 * @param ready false until the save has been read.
 * @param wash the pile on the board, finished or not. Null before one is opened.
 */
data class SockMatchState(
    val ready: Boolean = false,
    val progress: SockProgressDomain = SockProgressDomain(),
    val wash: WashDomain? = null,
    val notice: SockNotice? = null,
)
