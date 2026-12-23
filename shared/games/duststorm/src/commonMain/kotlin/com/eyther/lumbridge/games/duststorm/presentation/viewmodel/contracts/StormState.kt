package com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNews
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormPage

/**
 * What the pages show around the board.
 *
 * @param save null until it has been read.
 * @param night the one being played, for the board, which reads it on every frame.
 * @param tonight how that night is going, for everything that is not the board.
 * @param news the last thing worth a line of text, for a few seconds.
 * @param end how the last night went, once it is over.
 */
data class StormState(
    val save: StormSaveDomain? = null,
    val night: StormNight? = null,
    val tonight: StormNightDomain? = null,
    val page: StormPage = StormPage.Walking,
    val paused: Boolean = false,
    val combo: Int = 0,
    val boss: StormBossHealth? = null,
    val news: StormNews? = null,
    val end: StormEnd? = null,
)
