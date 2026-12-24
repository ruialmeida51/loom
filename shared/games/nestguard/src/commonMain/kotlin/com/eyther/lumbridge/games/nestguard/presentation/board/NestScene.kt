package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.PowerTuning
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestEffect
import com.eyther.lumbridge.games.nestguard.domain.battle.NestFoe
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import kotlin.time.Duration

/**
 * The room as it is played. Fingers on it are told to [onTapped], in the units of the game.
 *
 * @param look what the player is busy with right now.
 * @param held whether the battle waits, because it is paused or something covers the room.
 * @param finished whether how it ended is on show.
 * @param onPlayed moves the battle on and says what happened. The scene only shows it.
 */
internal class NestScene(
    private val battle: NestBattle,
    val view: BoardView,
    private val sprites: SpriteSheet,
    letters: BoardLetters,
    private val sounds: GameSounds,
    private val look: () -> BoardLook,
    private val held: () -> Boolean,
    private val finished: () -> Boolean,
    private val onPlayed: (seconds: Float) -> List<NestEffect>,
    private val onTapped: (at: BoardSpot) -> Unit,
) : GameScene, BoardTouch {

    private val room = battle.place.room
    private val floor = RoomDrawing(room = room, map = battle.map, view = view)
    private val ground = GroundDrawing(sprites = sprites, view = view)
    private val dust = DustDrawing(sprites = sprites, view = view)
    private val effects = EffectDrawing(sprites = sprites, view = view, letters = letters)
    private val spots = SpotDrawing(
        sprites = sprites,
        letters = letters,
        view = view,
        colours = room.colours,
    )
    private var seconds = 0f
    private var finger: Offset? = null

    // Everything on show, to work out where a power that is dragged in from outside is.
    private var area = view.room

    // Where a power is about to land, while it is dragged.
    private var aim by mutableStateOf<Aim?>(null)
    private var shownLook: BoardLook? = null
    private var shownAim: Aim? = null
    private var asked by mutableIntStateOf(0)
    private var shownAsked = 0

    override val restsFor: Duration
        get() {
            val finished = finished()
            // After its end the battle still counts down to the page that says how it ended.
            val waiting = finished || held() && battle.over == null
            val changed = look() != shownLook || aim != shownAim || asked != shownAsked
            return when {
                changed || !effects.settled || !spots.settled -> Duration.ZERO
                waiting -> Duration.INFINITE
                battle.foes.isEmpty() -> GameScene.DRIFT
                else -> Duration.ZERO
            }
        }

    /** Shows what a control changed in the battle, also while the battle waits. */
    fun showChange() {
        asked++
    }

    override fun onFrame(seconds: Float) {
        shownLook = look()
        shownAim = aim
        shownAsked = asked
        this.seconds += seconds
        for (effect in onPlayed(seconds)) {
            effects.add(effect)
            sounds.hear(effect)
            when (effect) {
                is NestEffect.Built -> spots.onChanged(effect.at)
                is NestEffect.Better -> spots.onChanged(effect.at)
                is NestEffect.Woken -> spots.onChanged(effect.at)
                else -> Unit
            }
        }
        effects.onFrame(seconds)
        spots.onFrame(seconds)
    }

    override fun DrawScope.draw(area: Rect) {
        this@NestScene.area = area
        val look = look()
        val shaken = effects.shaken(seconds)
        translate(left = shaken.x, top = shaken.y) {
            with(floor) { draw(area = area, margin = SHAKE_MARGIN) }
            with(ground) { drawUnder(battle = battle, seconds = seconds) }
            drawFreeSpots(look)
            drawPrize(
                sprites = sprites,
                room = room,
                at = view.place(battle.map.end),
                scale = 1.2f,
                left = battle.lives.toFloat() / NestTuning.LIVES,
            )
            drawDust { foe -> !foe.dust.flying && !foe.dust.boss }
            // Nobody hides a boss.
            drawDust { foe -> foe.dust.boss }
            for (helper in battle.helpers) with(spots) { drawTaken(helper, seconds) }
            for (helper in battle.helpers) {
                if (battle.canPickWay(helper)) with(spots) { drawChoice(helper, seconds) }
            }
            drawDust { foe -> foe.dust.flying }
            with(ground) { drawOver(battle = battle, seconds = seconds) }
            with(effects) { draw() }
        }
        drawReach(look)
        aim?.let { drawAim(it) }
    }

    override fun onDown(at: Offset) {
        finger = at
        look().armed?.let { armed -> aim = Aim(power = armed, at = view.spot(at)) }
    }

    override fun onMove(at: Offset) {
        finger = at
        aim = aim?.copy(at = view.spot(at))
    }

    override fun onUp(at: Offset) {
        if (finger != null) onTapped(view.spot(at))
        onCancel()
    }

    override fun onCancel() {
        finger = null
        aim = null
    }

    /**
     * Shows where [power] would land.
     *
     * @param part of the board from its left and top edge, from 0 to 1 each way.
     * @return the place, or null when it is not over the board.
     */
    fun aim(power: PowerDomain, part: Offset): BoardSpot? {
        val inside = part.x in 0f..1f && part.y in 0f..1f
        val at = area.topLeft + Offset(x = part.x * area.width, y = part.y * area.height)
        val spot = view.spot(at)
        aim = if (inside) Aim(power = power, at = spot) else null
        return if (inside) spot else null
    }

    fun stopAiming() {
        aim = null
    }

    private fun DrawScope.drawDust(which: (foe: NestFoe) -> Boolean) {
        for (foe in battle.foes) {
            if (which(foe)) with(dust) { draw(foe = foe, seconds = seconds) }
        }
    }

    private fun DrawScope.drawFreeSpots(look: BoardLook) {
        battle.map.spots.forEachIndexed { index, at ->
            if (battle.helperOn(index) != null) return@forEachIndexed
            with(spots) {
                drawFree(
                    at = at,
                    chosen = look.chosen == index,
                    calling = look.calling,
                    seconds = seconds,
                )
            }
        }
    }

    private fun DrawScope.drawReach(look: BoardLook) {
        val spot = look.chosen ?: return
        val at = view.place(battle.map.spots[spot])
        val helper = battle.helperOn(spot)
        if (helper != null) {
            drawRing(
                at = at,
                radius = helper.stats.reach,
                colour = helper.helper.colour,
                main = true,
            )
            return
        }
        for ((offered, reach) in look.reaches) {
            val main = look.pressed == offered
            if (look.pressed != null && !main) continue
            drawRing(at = at, radius = reach, colour = offered.colour, main = main)
        }
    }

    private fun DrawScope.drawRing(at: Offset, radius: Float, colour: Color, main: Boolean) {
        if (main) drawCircle(color = colour, radius = radius, center = at, alpha = 0.16f)
        drawCircle(
            color = colour,
            radius = radius,
            center = at,
            style = Stroke(
                width = if (main) 3f else 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f)),
            ),
        )
    }

    private fun DrawScope.drawAim(aim: Aim) {
        val at = view.place(battle.map.onPath(aim.at))
        val radius = PowerTuning.radius(aim.power)
        drawRing(at = at, radius = radius, colour = aim.power.colour, main = true)
        drawSprite(sprite = sprites[aim.power.sprite], at = at, scale = 0.9f, alpha = 0.75f)
    }

    private data class Aim(val power: PowerDomain, val at: BoardSpot)

    private companion object {
        const val SHAKE_MARGIN = 10f
    }
}
