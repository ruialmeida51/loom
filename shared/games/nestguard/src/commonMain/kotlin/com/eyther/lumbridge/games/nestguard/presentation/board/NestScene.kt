package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestFoe
import com.eyther.lumbridge.games.nestguard.domain.battle.NestGuardian
import com.eyther.lumbridge.games.nestguard.domain.battle.NestRoad
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.SpotDomain
import kotlin.math.sin

private const val HERO_SCALE = 1.12f
private const val HELD_SCALE = 1.3f
private const val DRAG_STARTS = 8f
private const val SPOT_INSET = 6f

/**
 * The room as it is played: heroes beside the path, dust on it, and one finger moving heroes.
 *
 * @param onPlayed moves the battle on. The scene only shows it.
 * @param moveNames shouted over the board when a big move goes off.
 */
internal class NestScene(
    private val battle: NestBattle,
    private val sprites: SpriteSheet,
    private val breath: BreathDrawing,
    letters: BoardLetters,
    private val sounds: GameSounds,
    moveNames: Map<HeroDomain, String>,
    private val onPlayed: (seconds: Float) -> Unit,
    private val onHeroMoved: (hero: HeroDomain, spot: SpotDomain) -> Unit,
) : GameScene, BoardTouch {

    private val effects = EffectDrawing(
        sprites = sprites,
        letters = letters,
        moveNames = moveNames,
    )
    private var seconds = 0f
    private var road = battle.road
    private var room = roomDrawing()
    private var held: HeldHero? = null
    private var chosen: HeroDomain? = null

    override fun onFrame(seconds: Float) {
        this.seconds += seconds
        onPlayed(seconds)
        for (effect in battle.takeEffects()) {
            effects.add(effect)
            sounds.hear(effect)
        }
        effects.onFrame(seconds)
        if (road !== battle.road) {
            road = battle.road
            room = roomDrawing()
            held = null
        }
    }

    override fun DrawScope.draw(area: Rect) {
        with(room) { draw(area = area, sprites = sprites) }
        drawPrize(
            sprites = sprites,
            room = battle.layout.room,
            at = room.end,
            scale = 1.15f,
            left = battle.lives,
        )
        if (held?.moved == true) drawFreeSpots()
        drawReach()
        for (guardian in battle.guardians) drawGuardian(guardian)
        for (foe in battle.foes.sortedBy(NestFoe::distance)) {
            drawFoe(
                sprites = sprites,
                foe = foe,
                boss = battle.rules.boss,
                at = battle.road.at(foe.distance).toOffset(),
                seconds = seconds,
            )
        }
        with(effects) { draw() }
        if (battle.glow > 0) {
            drawRect(
                color = LightColour,
                topLeft = area.topLeft,
                size = area.size,
                alpha = 0.09f * battle.glow.coerceAtMost(3f),
            )
        }
        if (battle.progress.climbing) {
            with(breath) {
                drawNight(area)
                drawGust(gust = battle.gust, seconds = seconds)
            }
        }
        drawHeld()
    }

    override fun onDown(at: Offset) {
        val spot = NestRoad.tileAt(BoardSpot(x = at.x, y = at.y))
        val hero = battle.guardians.firstOrNull { it.spot == spot }?.hero
        held = hero?.let { HeldHero(hero = it, from = at, at = at) }
        if (hero == null) chosen = null
    }

    override fun onMove(at: Offset) {
        val current = held ?: return
        val moved = current.moved || (at - current.from).getDistance() > DRAG_STARTS
        held = current.copy(at = at, moved = moved)
    }

    override fun onUp(at: Offset) {
        val current = held ?: return
        held = null
        if (current.moved) {
            onHeroMoved(current.hero, NestRoad.tileAt(BoardSpot(x = at.x, y = at.y)))
        } else {
            // A second tap hides the reach again.
            chosen = if (chosen == current.hero) null else current.hero
        }
    }

    override fun onCancel() {
        held = null
    }

    private fun roomDrawing(): RoomDrawing {
        val climb = battle.progress.climb
        val room = battle.layout.room
        return RoomDrawing(
            room = room,
            colours = if (climb != null && climb.climbing) {
                nightColours(climb.floor)
            } else {
                room.colours
            },
            road = battle.road,
        )
    }

    private fun DrawScope.drawGuardian(guardian: NestGuardian) {
        val hero = guardian.hero
        if (held?.hero == hero && held?.moved == true) return
        val at = guardian.middle.toOffset()
        if (battle.isReady(hero)) {
            drawCircle(
                color = LightColour,
                radius = 27f,
                center = at + Offset(x = 0f, y = 2f),
                alpha = 0.45f + 0.15f * sin(seconds * 5),
            )
        }
        drawHero(
            sprites = sprites,
            hero = hero,
            at = at + Offset(x = 0f, y = 3f),
            scale = HERO_SCALE,
            gear = battle.progress.hero(hero).gear,
            kick = guardian.kick,
        )
    }

    private fun DrawScope.drawFreeSpots() {
        for (column in 0 until NestRoad.COLUMNS) {
            for (row in 0 until NestRoad.ROWS) {
                val spot = SpotDomain(column = column, row = row)
                if (!battle.road.isBeside(spot)) continue
                val inside = NestRoad.TILE - SPOT_INSET * 2
                drawRoundRect(
                    color = Color(0xFF1E6B57),
                    topLeft = NestRoad.middle(spot).toOffset() -
                        Offset(x = inside / 2, y = inside / 2),
                    size = Size(width = inside, height = inside),
                    cornerRadius = CornerRadius(12f),
                    alpha = 0.6f,
                    style = Stroke(width = 1.5f),
                )
            }
        }
    }

    private fun DrawScope.drawReach() {
        val current = held
        val dragged = if (current != null && current.moved) current else null
        val hero = dragged?.hero ?: chosen ?: return
        val guardian = battle.guardians.firstOrNull { it.hero == hero } ?: return
        val centre = dragged?.at ?: guardian.middle.toOffset()
        val reach = battle.rules.power(hero).reach
        drawCircle(color = Color(0xFF1E6B57), radius = reach, center = centre, alpha = 0.13f)
        drawCircle(
            color = Color(0xFF1E6B57),
            radius = reach,
            center = centre,
            style = Stroke(width = 1.5f),
        )
    }

    private fun DrawScope.drawHeld() {
        val current = held ?: return
        if (!current.moved) return
        drawHero(
            sprites = sprites,
            hero = current.hero,
            at = current.at - Offset(x = 0f, y = 10f),
            scale = HELD_SCALE,
            gear = battle.progress.hero(current.hero).gear,
        )
    }
}
