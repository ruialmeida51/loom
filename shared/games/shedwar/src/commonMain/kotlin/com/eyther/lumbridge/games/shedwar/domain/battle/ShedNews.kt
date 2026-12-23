package com.eyther.lumbridge.games.shedwar.domain.battle

import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SpecialDomain

/** What has just happened, for whoever shows the battle. */
sealed interface ShedNews {
    data class CameOut(val fighter: Fighter) : ShedNews

    /** @param target null when the hit was for the shed. */
    data class Swung(val fighter: Fighter, val target: Fighter?) : ShedNews

    data class Struck(val fighter: Fighter, val damage: Int) : ShedNews

    /** @param coins what the other side gets for it. */
    data class Fell(val fighter: Fighter, val coins: Int) : ShedNews

    data class TurretShot(val side: SideDomain, val place: Int, val target: Fighter) : ShedNews

    data class ShedStruck(val side: SideDomain, val damage: Int) : ShedNews

    data class AgedUp(val side: SideDomain) : ShedNews

    data class Unleashed(val side: SideDomain, val special: SpecialDomain) : ShedNews

    data class TakenAway(val fighter: Fighter) : ShedNews
}
