package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay

private const val STILL = 5f

// Short, so that turning back takes a small move of the thumb.
private const val LONGEST = 32f

/**
 * Put a finger anywhere and pull. There is one speed: the hero goes at once and stops at once. The
 * stick follows a thumb that wanders off.
 */
internal class StormFinger : BoardTouch {
    var middle: Offset? = null
        private set
    var pull: Offset = Offset.Zero
        private set

    // Null while nobody touches the board.
    val way: StormWay?
        get() {
            if (middle == null) return null
            val length = pull.getDistance()
            if (length < STILL) return StormWay.Still
            return StormWay(x = pull.x / length, y = pull.y / length)
        }

    override fun onDown(at: Offset) {
        middle = at
        pull = Offset.Zero
    }

    // A finger that stayed down while a page was open goes on from where it is.
    override fun onMove(at: Offset) {
        val pulled = at - (middle ?: at)
        val length = pulled.getDistance()
        pull = if (length > LONGEST) pulled * (LONGEST / length) else pulled
        middle = at - pull
    }

    override fun onUp(at: Offset) = letGo()

    override fun onCancel() = letGo()

    fun letGo() {
        middle = null
    }
}
