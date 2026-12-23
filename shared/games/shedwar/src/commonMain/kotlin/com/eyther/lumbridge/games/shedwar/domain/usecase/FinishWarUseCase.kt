package com.eyther.lumbridge.games.shedwar.domain.usecase

import com.eyther.lumbridge.games.shedwar.domain.ShedTuning
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedBattle
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedSide
import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import com.eyther.lumbridge.games.shedwar.domain.model.StreetDomain
import com.eyther.lumbridge.games.shedwar.domain.model.WarDomain

/** What a war that is over leaves behind in the record. */
class FinishWarUseCase {
    operator fun invoke(
        record: ShedRecordDomain,
        war: WarDomain,
        battle: ShedBattle,
    ): ShedRecordDomain {
        val won = battle.loser == SideDomain.NEIGHBOUR
        return when (war) {
            is WarDomain.NextDoor -> if (won) {
                record.withWin(feud = war.feud, seconds = battle.seconds.toInt())
            } else {
                record
            }
            is WarDomain.Street -> record.copy(
                bestStreet = maxOf(record.bestStreet, war.street.number - if (won) 0 else 1),
                street = if (won) next(street = war.street, you = battle.you) else null,
            )
        }
    }

    private fun ShedRecordDomain.withWin(feud: FeudDomain, seconds: Int): ShedRecordDomain {
        val before = quickest[feud] ?: seconds
        return copy(
            wins = wins + (feud to (wins[feud] ?: 0) + 1),
            quickest = quickest + (feud to minOf(before, seconds)),
        )
    }

    /** The next neighbour finds the shed as the last one left it, with some of it put right. */
    private fun next(street: StreetDomain, you: ShedSide) = StreetDomain(
        number = street.number + 1,
        age = you.age,
        coins = you.coins + ShedTuning.cost(first = ShedTuning.STREET_COINS, age = you.age),
        experience = you.experience,
        turrets = you.turrets.map { it.age },
        places = you.places,
        lifePart = (you.life / you.mostLife + ShedTuning.STREET_MENDS).coerceAtMost(1f),
    )
}
