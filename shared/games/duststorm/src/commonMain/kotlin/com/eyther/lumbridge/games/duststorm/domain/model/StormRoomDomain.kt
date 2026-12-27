package com.eyther.lumbridge.games.duststorm.domain.model

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain.BIG_BUN
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain.DUKE
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain.FRIDGE
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain.GNOME
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain.LEFT_SOCK
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain.WARDROBE
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain.ARCADE
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain.CRAWLERS
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain.DUST
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain.GHOSTS
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain.LEFTOVERS
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain.VISITORS

/**
 * Where a night is spent.
 *
 * @param companies who comes, a quarter of the night each.
 * @param bosses in the order they wake up. The night ends with the last one.
 * @param lying what lies about for whoever walks far enough, always in the same places.
 * @param pay how much more a button is worth here than in the living room.
 * @param toughness how much more everybody can take here than in the living room.
 */
enum class StormRoomDomain(
    val companies: List<StormCompanyDomain>,
    val bosses: List<StormBossDomain>,
    val lying: List<StormItemDomain>,
    val pay: Float,
    val toughness: Float,
) {
    LIVING_ROOM(
        companies = listOf(DUST, GHOSTS, ARCADE, VISITORS),
        bosses = listOf(BIG_BUN, LEFT_SOCK, DUKE),
        lying = listOf(StormItemDomain.SLIPPERS, StormItemDomain.LUCKY_BUTTON),
        pay = 1f,
        toughness = 1f,
    ),
    KITCHEN(
        companies = listOf(LEFTOVERS, DUST, LEFTOVERS, ARCADE),
        bosses = listOf(LEFT_SOCK, BIG_BUN, FRIDGE),
        lying = listOf(
            StormItemDomain.SPOON,
            StormItemDomain.COFFEE,
            StormItemDomain.HONEY,
        ),
        pay = 1.2f,
        toughness = 1.35f,
    ),
    ATTIC(
        companies = listOf(GHOSTS, DUST, GHOSTS, VISITORS),
        bosses = listOf(BIG_BUN, DUKE, WARDROBE),
        lying = listOf(
            StormItemDomain.SPRING,
            StormItemDomain.CARDIGAN,
            StormItemDomain.FAIRY_LIGHTS,
        ),
        pay = 1.4f,
        toughness = 1.8f,
    ),
    GARDEN(
        companies = listOf(CRAWLERS, LEFTOVERS, CRAWLERS, VISITORS),
        bosses = listOf(LEFT_SOCK, DUKE, GNOME),
        lying = listOf(
            StormItemDomain.BATTERY,
            StormItemDomain.MITTENS,
            StormItemDomain.RUBBER_BAND,
            StormItemDomain.DOORBELL,
        ),
        pay = 1.6f,
        toughness = 2.4f,
    ),
    ;

    // Once this one is beaten the sun comes up.
    val dawnBoss: StormBossDomain get() = bosses.last()
}
