package com.eyther.lumbridge.games.shedwar.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedBattle
import kotlin.math.sin

/**
 * The garden while two sheds fight over it.
 *
 * @param onPlayed moves the war on. The scene only shows it.
 */
internal class ShedScene(
    private val battle: ShedBattle,
    private val sprites: SpriteSheet,
    private val effects: WarEffects,
    private val onPlayed: (seconds: Float) -> Unit,
) : GameScene, BoardTouch {

    private val backdrop = BackdropDrawing(sprites)
    private val sheds = ShedDrawing(sprites)
    private val drawing = FighterDrawing(sprites)
    private val camera = WarCamera()
    private var seconds = 0f
    private var finger = 0f

    override fun onFrame(seconds: Float) {
        this.seconds += seconds
        onPlayed(seconds)
        effects.onFrame(seconds = seconds, look = camera.at)
        camera.follow(target = whereItHappens(), seconds = seconds)
    }

    override fun DrawScope.draw(area: Rect) {
        camera.keepWithin(area.width)
        val left = camera.at - area.center.x
        val view = area.translate(Offset(x = left, y = 0f))
        translate(left = -left, top = sin(seconds * 70) * effects.quake * QUAKE) {
            drawAge(view)
            drawFightersAndSheds()
            for (leaver in effects.leavers) drawLeaver(leaver)
            for (shot in effects.shots) {
                drawSprite(sprite = sprites[shot.sprite], at = shot.at, turn = shot.turn)
            }
            for (show in effects.shows) with(show) { draw(sprites = sprites, view = view) }
            with(effects) { draw() }
        }
    }

    override fun onDown(at: Offset) {
        finger = at.x
    }

    override fun onMove(at: Offset) {
        camera.drag(at.x - finger)
        finger = at.x
    }

    private fun DrawScope.drawAge(view: Rect) = with(backdrop) {
        draw(age = battle.you.age, area = view, look = camera.at, seconds = seconds)
        if (effects.changing == 0f) return@with
        // The old age is wiped away from left to right.
        val edge = view.left + view.width * (1 - effects.changing)
        clipRect(left = edge, top = view.top, right = view.right, bottom = view.bottom) {
            draw(age = effects.ageBefore, area = view, look = camera.at, seconds = seconds)
        }
        drawRect(
            color = Color.White,
            topLeft = Offset(x = edge - 5, y = view.top),
            size = Size(width = 10f, height = view.height),
            alpha = 0.8f,
        )
    }

    private fun DrawScope.drawFightersAndSheds() {
        for (shed in listOf(battle.you, battle.neighbour)) {
            with(sheds) {
                draw(
                    shed = shed,
                    shaken = effects.shaken(shed.side),
                    fallen = if (battle.loser == shed.side) effects.fallen else 0f,
                    seconds = seconds,
                )
            }
        }
        val everybody = battle.you.fighters + battle.neighbour.fighters
        for (fighter in everybody.sortedBy { effects.motion(it).depth }) {
            with(drawing) {
                draw(
                    fighter = fighter,
                    motion = effects.motion(fighter),
                    hurrying = battle.side(fighter.side).hurrying,
                )
            }
        }
    }

    private fun DrawScope.drawLeaver(leaver: Leaver) {
        val fighter = leaver.fighter
        val at = Offset(
            x = leaver.from - fighter.ahead * leaver.back,
            y = Garden.GROUND - 26 + leaver.depth - leaver.lift,
        )
        if (leaver.taken) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xCCD8FFE0), Color(0x33D8FFE0)),
                    startY = -80f,
                    endY = Garden.GROUND,
                ),
                topLeft = Offset(x = leaver.from - 24, y = -80f),
                size = Size(width = 48f, height = Garden.GROUND + 80),
                alpha = leaver.fade,
            )
        }
        drawSprite(
            sprite = sprites[fighter.kind.sprite],
            at = at,
            scale = 1.1f,
            turn = -leaver.turn * fighter.ahead,
            alpha = leaver.fade,
            flip = fighter.ahead < 0,
        )
    }

    // Halfway between those who are furthest along, or at the shed while nobody is out.
    private fun whereItHappens(): Float {
        val loser = battle.loser
        if (loser != null) return battle.side(loser).door
        val yours = battle.you.fighters.maxOfOrNull { it.at }
        val his = battle.neighbour.fighters.minOfOrNull { it.at }
        return when {
            yours == null && his == null -> 0f
            yours == null -> his ?: 0f
            his == null -> yours
            his - yours > FAR_APART -> yours
            else -> (yours + his) / 2
        }
    }

    private companion object {
        const val FAR_APART = 330f
        const val QUAKE = 5f
    }
}
