package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * What a beaten stair pays.
 *
 * @param found left on the way when a stair was sneaked past.
 * @param rent what rented charms take off it.
 * @param practised how often blue wax practised the hand that beat the stair.
 */
data class PayDomain(
    val stair: Int,
    val hands: Int,
    val interest: Int,
    val charms: Int,
    val found: Int = 0,
    val rent: Int = 0,
    val practised: Int = 0,
) {
    val total: Int get() = stair + hands + interest + charms + found - rent
}
