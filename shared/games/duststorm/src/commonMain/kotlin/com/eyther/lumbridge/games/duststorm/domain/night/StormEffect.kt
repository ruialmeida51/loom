package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain

/** Something the board shows for a moment. The night itself has already moved on. */
sealed interface StormEffect {
    data class Hit(val x: Float, val y: Float, val harm: Float, val lucky: Boolean) : StormEffect
    data class Gone(
        val x: Float,
        val y: Float,
        val company: StormCompanyDomain,
        val boss: Boolean,
    ) : StormEffect
    data class Healed(val life: Int) : StormEffect
    data class FoundButtons(val x: Float, val y: Float, val count: Int) : StormEffect
    data class Broke(val x: Float, val y: Float) : StormEffect
    data object Ouch : StormEffect
    data object Cushioned : StormEffect
    data object Rang : StormEffect
    data object Whoosh : StormEffect
}
