package com.eyther.lumbridge.games.upstairs.domain.fight

import com.eyther.lumbridge.games.upstairs.domain.model.FightLineDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain

/** What just happened in a fight, for whoever draws it. */
sealed interface FightNews {
    data class Struck(val foe: FightFoe, val damage: Int, val blocked: Int) : FightNews
    data class Fell(val foe: FightFoe) : FightNews
    data class SweptAway(val foe: FightFoe) : FightNews
    data class Burned(val foe: FightFoe, val damage: Int) : FightNews
    data class GotAngry(val foe: FightFoe) : FightNews
    data class Moved(val foe: FightFoe) : FightNews

    /** @param foe null when the player did it to themselves. */
    data class Hurt(val damage: Int, val foe: FightFoe?) : FightNews
    data class Blocked(val amount: Int) : FightNews
    data class Matched(val suit: SuitDomain) : FightNews
    data class Played(val card: HeldCardDomain) : FightNews
    data class Said(val line: FightLineDomain) : FightNews
    data object MultiplierRose : FightNews
    data object Dealt : FightNews
}
