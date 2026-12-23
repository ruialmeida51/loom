package com.eyther.lumbridge.games.sockmatch.domain.model

/** It lies on the pile, with its middle at [x] and [y], until enough has been folded. */
data class SleepingCatDomain(val x: Float, val y: Float, val foldsLeft: Int)
