package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight

// Where the hero stands on the board. The room moves instead.
internal val HeroPlace = Offset(x = 195f, y = 0f)

/** What can be seen of the room, seen from where the hero is. */
internal class StormView(private val night: StormNight, private val area: Rect) {
    fun place(x: Float, y: Float): Offset =
        Offset(x = x - night.x + HeroPlace.x, y = y - night.y + HeroPlace.y)

    // Asked for everything on every frame, so it makes no new rectangle to ask.
    fun shows(place: Offset, around: Float = 60f): Boolean {
        val across = place.x >= area.left - around && place.x < area.right + around
        return across && place.y >= area.top - around && place.y < area.bottom + around
    }
}
