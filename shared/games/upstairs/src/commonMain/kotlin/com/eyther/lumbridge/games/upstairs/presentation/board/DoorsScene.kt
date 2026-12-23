package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.presentation.text.name
import com.eyther.lumbridge.games.upstairs.presentation.text.text
import kotlin.math.sin

private const val DOOR_WIDTH = 50f
private const val DOOR_TOP = 36f
private const val DOOR_HEIGHT = 68f
private const val BOSS_SIZE = 1.35f
private const val BIG_EYES = 1.4f
private const val TEETH = 5
private val Glow = Color(0xFFFFE27A)

/** The doors of one floor, the way taken so far and the way that is open. */
internal class DoorsScene(
    private val climb: ClimbDomain,
    private val sprites: SpriteSheet,
    private val room: RoomDrawing,
    private val names: Map<DoorDomain, String>,
    private val bossName: String,
    private val letters: BoardLetters,
) : GameScene {

    private val boss = StairsTuning.Bosses[climb.floor % StairsTuning.Bosses.size]
    private var seconds = 0f

    override fun onFrame(seconds: Float) {
        this.seconds += seconds
    }

    override fun DrawScope.draw(area: Rect) {
        with(room) { draw(area) }
        drawRect(color = Color(0x73060E11), topLeft = area.topLeft, size = area.size)
        drawStairs()
        climb.rooms.forEachIndexed { row, doors ->
            doors.forEachIndexed { lane, door -> drawPlace(row = row, lane = lane, door = door) }
        }
        val open = climb.atBoss
        drawDoor(door = DoorDomain.BOSS, at = BossDoor, size = BOSS_SIZE, open = open, been = false)
        drawName(text = bossName, at = BossDoor + Offset(x = 0f, y = 58f), open = open)
    }

    private fun DrawScope.drawPlace(row: Int, lane: Int, door: DoorDomain) {
        val at = doorPlace(row = row, lane = lane)
        val open = climb.canOpen(row = row, lane = lane)
        val been = climb.path.getOrNull(row) == lane
        val passed = row < climb.row && !been
        drawDoor(
            door = door,
            at = at,
            size = 1f,
            open = open,
            been = been,
            alpha = if (passed) 0.3f else 1f,
        )
        if (been && row == climb.row - 1) {
            drawPicture(sprites = sprites, picture = climb.hero.picture, at = at, scale = 0.9f)
        }
        if (row >= climb.row) {
            val name = names.getValue(door)
            drawName(text = name, at = at + Offset(x = 0f, y = 44f), open = open)
        }
    }

    private fun DrawScope.drawStairs() {
        for (row in climb.rooms.indices) {
            for (from in 0 until StairsTuning.LANES) {
                if (row == climb.rooms.lastIndex) {
                    drawFlight(row = row, from = from, to = null)
                } else {
                    val near = (from - 1..from + 1).filter { it in 0 until StairsTuning.LANES }
                    for (to in near) drawFlight(row = row, from = from, to = to)
                }
            }
        }
    }

    private fun DrawScope.drawFlight(row: Int, from: Int, to: Int?) {
        val taken = climb.path.getOrNull(row) == from
        val next = climb.path.getOrNull(row + 1)
        val lit = taken && (row == climb.row - 1 || next == to)
        val start = doorPlace(row = row, lane = from) - Offset(x = 0f, y = 30f)
        val end = if (to == null) {
            BossDoor + Offset(x = 0f, y = 70f)
        } else {
            doorPlace(row = row + 1, lane = to) + Offset(x = 0f, y = 54f)
        }
        drawLine(
            color = if (lit) Gold else Paper.copy(alpha = 0.2f),
            start = start,
            end = end,
            strokeWidth = if (lit) 4f else 3f,
            cap = StrokeCap.Round,
            pathEffect = if (lit) null else Dots,
        )
    }

    private fun DrawScope.drawDoor(
        door: DoorDomain,
        at: Offset,
        size: Float,
        open: Boolean,
        been: Boolean,
        alpha: Float = 1f,
    ) = withTransform(
        transformBlock = {
            val bob = if (open) sin(seconds * 4 + at.x) * 2 else 0f
            translate(left = at.x, top = at.y + bob)
            scale(scaleX = size, scaleY = size, pivot = Offset.Zero)
        },
    ) {
        if (open) {
            drawRoundRect(
                color = Gold.copy(alpha = 0.26f),
                topLeft = Offset(x = -36f, y = -46f),
                size = Size(width = 72f, height = 88f),
                cornerRadius = CornerRadius(18f),
            )
        }
        drawPath(
            path = Frame,
            color = if (been) Color(0xFF223A3E) else door.colour,
            alpha = alpha,
        )
        if (!been) drawBehindTheDoor(door = door, blink = blinks(at), alpha = alpha)
        drawPath(path = Frame, color = Ink, alpha = alpha, style = Stroke(width = 2.6f))
    }

    private fun DrawScope.drawBehindTheDoor(door: DoorDomain, blink: Boolean, alpha: Float) {
        val picture = door.picture
        when {
            picture != null -> drawPicture(
                sprites = sprites,
                picture = picture,
                at = Offset(x = 0f, y = -2f),
                alpha = alpha,
            )
            door == DoorDomain.BOSS -> clipPath(Frame) {
                drawSprite(
                    sprite = sprites[boss.bossSprite],
                    at = Offset(x = 0f, y = 3f),
                    scale = 0.78f,
                    alpha = alpha,
                )
            }
            door == DoorDomain.AJAR -> {
                drawPath(path = Gap, color = Color(0xFF050A0C), alpha = alpha)
                drawEyes(x = 13f, apart = 4f, size = 0.52f, alpha = alpha)
            }
            blink -> Unit
            else -> {
                val large = door == DoorDomain.BREATHING
                drawEyes(
                    x = 0f,
                    apart = if (large) 9f else 7.5f,
                    size = if (large) BIG_EYES else 1f,
                    alpha = alpha,
                )
                if (large) drawPath(path = Teeth, color = Glow, alpha = alpha)
            }
        }
    }

    private fun DrawScope.drawEyes(x: Float, apart: Float, size: Float, alpha: Float) {
        for (side in listOf(-apart, apart)) {
            drawOval(
                color = Glow,
                topLeft = Offset(x = x + side - 3.6f * size, y = -8 - 5 * size),
                size = Size(width = 7.2f * size, height = 10 * size),
                alpha = alpha,
            )
        }
    }

    private fun DrawScope.drawName(text: String, at: Offset, open: Boolean) = with(letters) {
        write(
            text = text,
            at = at,
            size = 13f,
            colour = if (open) Color(0xFFFFF7E6) else Color(0xFFB9C6C2),
            outline = Ink,
        )
    }

    private fun blinks(at: Offset) = (seconds * 0.3f + at.x * 0.37f + at.y * 0.21f) % 1 < 0.04f

    private companion object {
        val Dots = PathEffect.dashPathEffect(intervals = floatArrayOf(4f, 8f))
        val Frame = Path().apply {
            addRoundRect(
                RoundRect(
                    left = -DOOR_WIDTH / 2,
                    top = -DOOR_TOP,
                    right = DOOR_WIDTH / 2,
                    bottom = DOOR_HEIGHT - DOOR_TOP,
                    topLeftCornerRadius = CornerRadius(22f),
                    topRightCornerRadius = CornerRadius(22f),
                    bottomRightCornerRadius = CornerRadius(4f),
                    bottomLeftCornerRadius = CornerRadius(4f),
                ),
            )
        }
        val Gap = Path().apply {
            moveTo(x = 4f, y = -32f)
            lineTo(x = 23f, y = -24f)
            lineTo(x = 23f, y = 30f)
            lineTo(x = 4f, y = 30f)
            close()
        }
        val Teeth = Path().apply {
            for (tooth in 0 until TEETH) {
                moveTo(x = -15f + tooth * 6, y = 6f)
                lineTo(x = -9f + tooth * 6, y = 6f)
                lineTo(x = -12f + tooth * 6, y = 13f)
                close()
            }
        }
    }
}

private val FoeDomain.bossSprite: String
    get() = when (this) {
        FoeDomain.LEFT_SOCK -> "left_sock"
        FoeDomain.DUKE_DUSTIN -> "duke"
        else -> "big_bun"
    }
