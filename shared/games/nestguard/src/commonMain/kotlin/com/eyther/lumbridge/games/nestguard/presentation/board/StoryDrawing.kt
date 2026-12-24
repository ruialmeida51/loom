package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.presentation.text.lines
import kotlin.math.abs
import kotlin.math.sin

private const val FLOOR_TOP = 500f
private const val STRIPE = 60f
private const val STRIPE_WIDTH = 22f
private const val HOP = 22f
private const val HOPS = 5f

// From the middle of a portrait down to its feet, in the units of the portrait.
private const val FEET = 156f
private val HelperFeet = Offset(x = 86f, y = 558f)
private val DukeFeet = Offset(x = 260f, y = 540f)
private val BossPlace = Offset(x = 258f, y = 432f)

/** One moment of the story: whoever speaks is bigger, and hops when they start. */
internal class StoryDrawing(
    private val scene: StorySceneDomain,
    private val room: RoomDomain,
    private val sprites: SpriteSheet,
    private val letters: BoardLetters,
    line: Int,
) {
    private val told = scene.lines.take(line + 1)
    private val speaking = told.lastOrNull()
    private val helper = told.lastOrNull { it.helper != null }?.helper
    private val boss = told.lastOrNull { it.boss != null }?.boss

    /** @param started from 0 to 1 while the hop lasts. */
    fun DrawScope.draw(area: Rect, started: Float) {
        drawBackdrop(area)
        val hop = abs(sin(started * HOPS)) * (1 - started) * HOP
        boss?.let { drawBoss(boss = it, hop = if (speaking?.boss != null) hop else 0f) }
        helper?.let { speaker ->
            val talking = speaking?.helper != null
            drawPortrait(
                name = speaker.portrait,
                feet = HelperFeet - Offset(x = 0f, y = if (talking) hop else 0f),
                scale = if (talking) 0.7f else 0.6f,
            )
        }
        if (scene == StorySceneDomain.OPENING && boss != null) {
            drawSprite(sprite = sprites["lid"], at = Offset(x = 330f, y = 520f))
        }
    }

    private fun DrawScope.drawBackdrop(area: Rect) {
        val colours = room.colours
        drawRect(color = colours.wall, topLeft = area.topLeft, size = area.size)
        var across = area.left - area.left.mod(STRIPE) + 14
        while (across < area.right) {
            drawRect(
                color = colours.road,
                topLeft = Offset(x = across, y = area.top),
                size = Size(width = STRIPE_WIDTH, height = FLOOR_TOP - area.top),
                alpha = 0.35f,
            )
            across += STRIPE
        }
        drawRect(
            color = colours.floor,
            topLeft = Offset(x = area.left, y = FLOOR_TOP),
            size = Size(width = area.width, height = area.bottom - FLOOR_TOP),
        )
        drawRect(
            color = colours.edge,
            topLeft = Offset(x = area.left, y = FLOOR_TOP - 10),
            size = Size(width = area.width, height = 14f),
        )
    }

    private fun DrawScope.drawBoss(boss: DustDomain, hop: Float) {
        val talking = speaking?.boss != null
        val asleep = speaking?.asleep == true
        val beaten = asleep || scene in BeatenScenes && boss != DustDomain.DUKE
        drawOval(
            color = InkColour,
            topLeft = Offset(x = 166f, y = 500f),
            size = Size(width = 184f, height = 40f),
            alpha = 0.13f,
        )
        if (boss == DustDomain.DUKE && !asleep) {
            drawPortrait(
                name = DUKE_PORTRAIT,
                feet = DukeFeet - Offset(x = 0f, y = hop),
                scale = if (talking) 0.72f else 0.62f,
            )
            return
        }
        drawSprite(
            sprite = sprites[if (beaten) boss.calmSprite else boss.sprite],
            at = BossPlace - Offset(x = 0f, y = hop),
            scale = if (talking) 3.8f else 3.3f,
        )
        if (asleep) drawSnores()
    }

    private fun DrawScope.drawPortrait(name: String, feet: Offset, scale: Float) = drawSprite(
        sprite = sprites[name],
        at = feet - Offset(x = 0f, y = FEET * scale),
        scale = scale,
    )

    private fun DrawScope.drawSnores() = repeat(3) { index ->
        with(letters) {
            write(
                text = if (index == 2) "Z" else "z",
                at = Offset(x = 336f + index * 14, y = 330f - index * 28),
                size = 30f,
                colour = Color.White,
            )
        }
    }

    private companion object {
        val BeatenScenes = setOf(StorySceneDomain.KITCHEN_CLEAN, StorySceneDomain.LIVING_ROOM_CLEAN)
    }
}
