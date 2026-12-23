package com.eyther.lumbridge.games.nestguard.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.BossDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.presentation.text.lines
import kotlin.math.abs
import kotlin.math.sin

private const val FLOOR_TOP = 500f
private const val STRIPE = 60f
private const val STRIPE_WIDTH = 22f
private const val HOP = 22f
private const val HOPS = 5f
private val HeroPlace = Offset(x = 104f, y = 490f)
private val BossPlace = Offset(x = 258f, y = 432f)

/** One moment of the story: whoever speaks is bigger, and hops when they start. */
internal class StoryDrawing(
    private val progress: NestProgressDomain,
    private val sprites: SpriteSheet,
    private val letters: BoardLetters,
    private val line: Int,
) {
    private val scene = progress.scene
    private val told = scene?.lines.orEmpty().take(line + 1)
    private val speaking = told.lastOrNull()
    private val hero = told.lastOrNull { it.hero != null }?.hero
    private val boss = told.lastOrNull { it.boss != null }?.boss

    /** @param started from 0 to 1 while the hop lasts. */
    fun DrawScope.draw(area: Rect, started: Float) {
        drawBackdrop(area)
        val hop = abs(sin(started * HOPS)) * (1 - started) * HOP
        boss?.let { drawBoss(boss = it, hop = if (speaking?.boss != null) hop else 0f) }
        hero?.let { drawHero(hero = it, hop = if (speaking?.hero != null) hop else 0f) }
        if (scene == StorySceneDomain.OPENING && boss != null) {
            drawSprite(sprite = sprites["lid"], at = Offset(x = 330f, y = 520f))
        }
    }

    private fun DrawScope.drawBackdrop(area: Rect) {
        val colours = progress.room.colours
        drawRect(color = colours.wall, topLeft = area.topLeft, size = area.size)
        var across = area.left - area.left.mod(STRIPE) + 14
        while (across < area.right) {
            drawRect(
                color = colours.skirting,
                topLeft = Offset(x = across, y = area.top),
                size = Size(width = STRIPE_WIDTH, height = FLOOR_TOP - area.top),
                alpha = 0.5f,
            )
            across += STRIPE
        }
        drawRect(
            color = colours.floor,
            topLeft = Offset(x = area.left, y = FLOOR_TOP),
            size = Size(width = area.width, height = area.bottom - FLOOR_TOP),
        )
        drawRect(
            color = colours.skirting,
            topLeft = Offset(x = area.left, y = FLOOR_TOP - 10),
            size = Size(width = area.width, height = 14f),
        )
    }

    private fun DrawScope.drawBoss(boss: BossDomain, hop: Float) {
        val talking = speaking?.boss != null
        val asleep = speaking?.asleep == true
        val calm = asleep || scene in BeatenScenes
        drawOval(
            color = InkColour,
            topLeft = Offset(x = 166f, y = 500f),
            size = Size(width = 184f, height = 40f),
            alpha = 0.13f,
        )
        drawSprite(
            sprite = sprites[boss.sprite(calm = calm && (asleep || boss != BossDomain.DUKE))],
            at = BossPlace - Offset(x = 0f, y = hop),
            scale = if (talking) 3.8f else 3.3f,
        )
        if (asleep) drawSnores()
    }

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

    private fun DrawScope.drawHero(hero: HeroDomain, hop: Float) = drawHero(
        sprites = sprites,
        hero = hero,
        at = HeroPlace - Offset(x = 0f, y = hop),
        scale = if (speaking?.hero != null) 4.1f else 3.5f,
        gear = progress.hero(hero).gear,
    )

    private companion object {
        val BeatenScenes = setOf(
            StorySceneDomain.KITCHEN_CLEAN,
            StorySceneDomain.LIVING_ROOM_CLEAN,
            StorySceneDomain.ATTIC_CLEAN,
        )
    }
}
