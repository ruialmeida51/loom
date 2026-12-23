package com.eyther.lumbridge.games.duststorm.domain.night

/** Which way, and how fast from 0 to 1. */
data class StormWay(val x: Float, val y: Float) {
    companion object {
        val Still = StormWay(x = 0f, y = 0f)
    }
}
