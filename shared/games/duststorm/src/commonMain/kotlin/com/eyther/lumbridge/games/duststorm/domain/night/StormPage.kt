package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain

/** What the night is waiting for. It only moves while it is being walked. */
sealed interface StormPage {
    data object Walking : StormPage
    data class Idea(val ideas: List<StormIdeaDomain>) : StormPage
    data class Level(val picks: List<StormPickDomain>) : StormPage
    data class Chest(val things: List<StormPickDomain>) : StormPage
    data object Dawn : StormPage
    data object Over : StormPage
}
