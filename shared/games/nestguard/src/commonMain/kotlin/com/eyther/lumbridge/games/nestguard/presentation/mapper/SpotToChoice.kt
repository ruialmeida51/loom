package com.eyther.lumbridge.games.nestguard.presentation.mapper

import com.eyther.lumbridge.games.nestguard.domain.HelperTuning
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.BuildOffer
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.SpotChoice
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.WayOffer

internal fun NestBattle.choiceOn(spot: Int): SpotChoice {
    val at = map.spots[spot]
    val helper = helperOn(spot) ?: return SpotChoice.Build(
        spot = spot,
        at = at,
        offers = HelperDomain.entries.filter { it in allowedHelpers }.map { offered ->
            val price = HelperTuning.price(offered)
            BuildOffer(helper = offered, price = price, affordable = price <= buttons)
        },
    )
    if (!helper.choosing) {
        val price = helper.levelPrice
        return SpotChoice.Improve(
            spot = spot,
            at = at,
            built = helper.built,
            levelPrice = price,
            affordable = price != null && price <= buttons,
            worth = helper.worth,
        )
    }
    return SpotChoice.PickWay(
        spot = spot,
        at = at,
        built = helper.built,
        offers = WayDomain.of(helper.helper).map { way ->
            val price = HelperTuning.wayPrice(way)
            WayOffer(way = way, price = price, affordable = price <= buttons)
        },
        worth = helper.worth,
    )
}
