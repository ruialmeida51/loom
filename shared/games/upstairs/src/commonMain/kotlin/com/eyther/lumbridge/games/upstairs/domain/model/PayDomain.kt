package com.eyther.lumbridge.games.upstairs.domain.model

/** What a beaten stair pays. */
data class PayDomain(val stair: Int, val hands: Int, val interest: Int, val charms: Int) {
    val total: Int get() = stair + hands + interest + charms
}
