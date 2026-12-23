package com.eyther.lumbridge.games.shedwar.domain.usecase

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.shedwar.domain.ShedTuning
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedBattle
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedOrders
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedSide
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import com.eyther.lumbridge.games.shedwar.domain.model.StreetDomain
import com.eyther.lumbridge.games.shedwar.domain.model.WarDomain
import kotlin.random.Random

/** Puts up both sheds. The neighbour is as good at this as the war says. */
class StartWarUseCase {
    operator fun invoke(war: WarDomain): ShedBattle = start(war = war, seed = Random.nextInt())

    internal fun start(war: WarDomain, seed: Int): ShedBattle {
        val plan = when (war) {
            is WarDomain.NextDoor -> ShedTuning.plan(war.feud)
            is WarDomain.Street -> ShedTuning.plan(war.street.number)
        }
        val yours = when (war) {
            is WarDomain.NextDoor -> StreetDomain(coins = ShedTuning.FIRST_COINS)
            is WarDomain.Street -> war.street
        }
        val theirs = StreetDomain(
            age = yours.age,
            coins = ShedTuning.cost(first = ShedTuning.FIRST_COINS, age = yours.age),
            turrets = yours.turrets.take(1),
        )
        return ShedBattle(
            you = ShedSide(side = SideDomain.YOU, start = yours),
            neighbour = ShedSide(side = SideDomain.NEIGHBOUR, start = theirs),
            pay = plan.pay,
            orders = ShedOrders(
                side = SideDomain.NEIGHBOUR,
                plan = plan,
                dice = Dice(seed = seed),
            ),
        )
    }
}
