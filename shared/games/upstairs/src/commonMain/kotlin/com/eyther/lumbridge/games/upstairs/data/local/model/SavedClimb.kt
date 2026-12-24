package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

/** The climb is being played unless it has a [pay], has a [shop] or is at the [top]. */
@Serializable
internal data class SavedClimb(
    val hero: String,
    val seed: Int,
    val luck: Int,
    val deck: List<SavedCard>,
    val firstDeck: Int,
    val stair: Int,
    val climbed: Int,
    val score: String,
    val hands: Int,
    val swaps: Int,
    val hand: List<Int>,
    val pile: List<Int>,
    val charms: List<SavedCharm>,
    val treats: List<String>,
    val buttons: Int,
    val levels: Map<String, Int>,
    val played: Map<String, Int>,
    val playedHere: List<String>,
    val napping: List<String>,
    val ignored: String? = null,
    val locked: List<String>,
    val swappedAway: Int,
    val sneaks: Int,
    val bestHand: String,
    val endless: Boolean,
    val day: String? = null,
    val pay: SavedPay? = null,
    val shop: SavedShop? = null,
    val top: Boolean = false,
)
