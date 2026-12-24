package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * What the ghost has on the table. Whatever is bought is gone from it.
 *
 * @param lessons kinds of hand that can be practised here.
 * @param looks how often the table was turned over, which costs more each time.
 */
data class ShopDomain(
    val charms: List<CharmDomain>,
    val treats: List<TreatDomain>,
    val lessons: List<HandKindDomain>,
    val looks: Int = 0,
)
