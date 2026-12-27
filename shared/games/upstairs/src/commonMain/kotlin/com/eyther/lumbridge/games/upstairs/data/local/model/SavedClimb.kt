package com.eyther.lumbridge.games.upstairs.data.local.model

import kotlinx.serialization.Serializable

/**
 * The climb is being played unless it has a [pay], a [shop] or a [parcel], is [choosing] or is at
 * the [top].
 */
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
    val trouble: String? = null,
    val alterations: List<String> = emptyList(),
    val onSale: List<String> = emptyList(),
    val waiting: List<String> = emptyList(),
    val cardsLost: Int = 0,
    val cardsMore: Int = 0,
    val rulesPassed: Int = 0,
    val hasComplained: Boolean = false,
    val lastTreat: String? = null,
    val bestHand: String,
    val endless: Boolean,
    val day: String? = null,
    val pay: SavedPay? = null,
    val shop: SavedShop? = null,
    val parcel: SavedOpenParcel? = null,
    val choosing: Boolean = false,
    val top: Boolean = false,
)
