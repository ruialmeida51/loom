package com.eyther.lumbridge.games.duststorm.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay

private const val STILL = 5f
private const val FULL_SPEED = 34f
private const val LONGEST = 48f

/** Put a finger anywhere and pull. The stick follows a thumb that wanders off. */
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
            val pace = (length / FULL_SPEED).coerceAtMost(1f) / length
            return StormWay(x = pull.x * pace, y = pull.y * pace)
        }

    override fun onDown(at: Offset) {
        middle = at
        pull = Offset.Zero
    }

    override fun onMove(at: Offset) {
        val from = middle ?: return
        val pulled = at - from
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
