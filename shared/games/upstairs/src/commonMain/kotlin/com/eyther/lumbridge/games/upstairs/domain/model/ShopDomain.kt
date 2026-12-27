package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * What the ghost has on the table. Whatever is bought is gone from it.
 *
 * @param lessons kinds of hand that can be practised here.
 * @param looks how often the table was turned over, which costs more each time.
 * @param freeLooks how many of those cost nothing.
 * @param isFree everything but the alterations costs nothing until the table is turned over.
 */
data class ShopDomain(
    val charms: List<CharmOfferDomain>,
    val treats: List<TreatDomain>,
    val lessons: List<HandKindDomain>,
    val parcels: List<ParcelDomain> = emptyList(),
    val looks: Int = 0,
    val freeLooks: Int = 0,
    val isFree: Boolean = false,
)
