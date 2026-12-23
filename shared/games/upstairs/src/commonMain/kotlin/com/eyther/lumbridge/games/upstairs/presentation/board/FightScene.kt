package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.upstairs.domain.fight.FightFoe
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.FoeSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.plan
import kotlin.math.abs
import kotlin.math.sin

private const val TABLE_TOP = 540f
private const val CROWD = 3
private const val LIFTED_SIZE = 1.36f
private const val DRAGGED_ABOVE = 40f
private const val NEAR_LIFTED = 74f
private val FoeRows = 110f..430f
private val LiftedRows = 534f..730f

/**
 * A fight as it is played. One tap lifts a card and a second plays it. A card can also be
 * dragged onto whoever it is for.
 *
 * @param onPlayed moves the fight on. The scene only shows it.
 * @param onCard is given nobody when the card was not aimed.
 */
internal class FightScene(
    private val fight: StairsFight,
    private val room: RoomDrawing,
    private val hero: HeroCorner,
    private val foes: FoeDrawing,
    private val cards: CardDrawing,
    private val effects: FightEffects,
    private val onPlayed: (seconds: Float) -> Unit,
    private val onCard: (index: Int, target: FightFoe?) -> Unit,
) : GameScene, BoardTouch {

    private var seconds = 0f
    private var held: HeldCard? = null

    // The page around the board makes room for a lifted card.
    var lifted: Int? by mutableStateOf(null)
        private set

    override fun onFrame(seconds: Float) {
        this.seconds += seconds
        onPlayed(seconds)
        effects.onFrame(seconds)
        val index = lifted
        if (index != null && index >= fight.cards.size) putDown()
    }

    override fun DrawScope.draw(area: Rect) {
        val shaken = effects.shaken()
        translate(left = shaken.x, top = shaken.y) {
            with(room) {
                draw(area)
                drawEyes(watched = watched(), seconds = seconds)
            }
            drawFoes()
            drawTargets()
            with(hero) {
                drawHero(fight = fight, acting = fight.busy, seconds = seconds)
                drawMultiplier(
                    fight = fight,
                    bump = effects.bump,
                    hint = lifted == null,
                    seconds = seconds,
                )
            }
            drawHand()
            drawLifted()
            drawFlying()
            with(effects) { draw() }
        }
        if (effects.hurt > 0) {
            drawRect(
                color = Color(0xFFA31E28),
                topLeft = area.topLeft,
                size = area.size,
                alpha = effects.hurt,
            )
        }
    }

    override fun onDown(at: Offset) {
        val fan = HandFan(fight.cards.size)
        val index = lifted
        val onLifted = index != null && at.y in LiftedRows &&
            abs(at.x - fan.lifted(index).x) < NEAR_LIFTED
        val card = if (onLifted) index else fan.cardAt(at)
        if (card != null) {
            held = HeldCard(index = card, from = at, at = at, wasLifted = card == index)
            lifted = card
            return
        }
        val foe = foeAt(at)
        if (index != null && foe != null) play(index = index, target = foe) else putDown()
    }

    override fun onMove(at: Offset) {
        held = held?.copy(at = at)
    }

    override fun onUp(at: Offset) {
        val card = held?.copy(at = at) ?: return
        held = null
        when {
            card.moved && at.y < TABLE_TOP -> play(index = card.index, target = foeAt(at))
            !card.moved && card.wasLifted -> play(index = card.index, target = null)
        }
    }

    override fun onCancel() {
        held = null
    }

    private fun play(index: Int, target: FightFoe?) {
        val before = fight.cards.size
        onCard(index, target)
        if (fight.cards.size != before || fight.playedThisTurn == 0) putDown()
    }

    private fun putDown() {
        lifted = null
        held = null
    }

    private fun watched(): Float = held?.at?.x ?: (195 + sin(seconds * 0.4f) * 160)

    private fun foeAt(at: Offset): FightFoe? {
        if (at.y !in FoeRows) return null
        return fight.standing.minByOrNull { abs(effects.motion(it).x - at.x) }
    }

    private fun DrawScope.drawFoes() {
        val showing = effects.foes
        val crowded = showing.size >= CROWD
        with(foes) {
            for (foe in showing) {
                val motion = effects.motion(foe)
                draw(foe = foe, motion = motion, crowded = crowded, seconds = seconds)
                if (!foe.standing || fight.result != null) continue
                drawPlan(foe = foe, plan = fight.plan(foe), x = motion.x, crowded = crowded)
            }
        }
    }

    private fun DrawScope.drawTargets() {
        val card = lifted?.let { fight.cards.getOrNull(it) } ?: return
        if (!card.card.aimed) return
        val target = held?.let { foeAt(it.at) }
        for (foe in fight.standing) {
            val boss = foe.foe.size == FoeSizeDomain.BOSS
            drawRoundRect(
                color = if (foe == target) Gold else Gold.copy(alpha = 0.5f),
                topLeft = Offset(
                    x = effects.motion(foe).x - 58,
                    y = if (boss) 206f else 270f,
                ),
                size = Size(width = 116f, height = if (boss) 176f else 112f),
                cornerRadius = CornerRadius(24f),
                style = Stroke(
                    width = if (foe == target) 4f else 2.5f,
                    pathEffect = PathEffect.dashPathEffect(
                        intervals = floatArrayOf(9f, 7f),
                        phase = -seconds * 20,
                    ),
                ),
            )
        }
    }

    private fun DrawScope.drawHand() {
        val fan = HandFan(fight.cards.size)
        fight.cards.forEachIndexed { index, card ->
            if (index == lifted) return@forEachIndexed
            val dealt = (effects.sinceDealt * 5 - index * 0.25f).coerceIn(0f, 1f)
            val place = fan.place(index)
            val cost = fight.cost(card)
            with(cards) {
                draw(
                    card = card,
                    cost = cost,
                    affordable = cost <= fight.steam,
                    at = Offset(
                        x = 195 + (place.x - 195) * dealt,
                        y = place.y + (1 - dealt) * 160,
                    ),
                    turn = fan.turn(index),
                )
            }
        }
    }

    private fun DrawScope.drawLifted() {
        val index = lifted ?: return
        val card = fight.cards.getOrNull(index) ?: return
        val finger = held
        val cost = fight.cost(card)
        with(cards) {
            draw(
                card = card,
                cost = cost,
                affordable = cost <= fight.steam,
                at = if (finger != null && finger.moved) {
                    finger.at - Offset(x = 0f, y = DRAGGED_ABOVE)
                } else {
                    HandFan(fight.cards.size).lifted(index)
                },
                size = LIFTED_SIZE,
            )
        }
    }

    private fun DrawScope.drawFlying() {
        for (flying in effects.flying) {
            with(cards) {
                draw(
                    card = flying.card,
                    cost = flying.card.card.steam,
                    affordable = true,
                    at = Offset(x = 195f, y = 560 - flying.part * 200),
                    size = 1.1f * (1 - flying.part * 0.7f),
                    alpha = 1 - flying.part,
                )
            }
        }
    }
}
