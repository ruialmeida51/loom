package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSprite
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import kotlin.math.floor

private const val SKY_TOP = -80 * PIXEL
private const val STARS_TOP = 10 * PIXEL
private const val SUN_LEFT = 170 * PIXEL
private const val SUN_DOWN = 190 * PIXEL
private const val FAR_TOP = 210 * PIXEL
private const val TOWN_TOP = 250 * PIXEL
private const val FAR_PACE = 0.05f
private const val TOWN_PACE = 0.17f
private const val CLOUD_PACE = 0.02f

// Clouds come round again after this many points.
private const val CLOUDS_APART = 760f

/**
 * Everything behind the roofs: strips that go past more slowly the further away they are. Each of
 * them fits on to its own other end.
 */
internal class PlaceDrawing(private val sheet: PixelSheet, private val place: PlaceDomain) {
    private val sky = sheet[SKY]
    private val stars = if (STARS in sheet.names) sheet[STARS] else null
    private val sun = sheet["sun"]
    private val far = sheet["far"]
    private val town = sheet["town"]
    private val clouds = listOf(
        Cloud(sprite = sheet["cloud_1"], at = Offset(x = 20f, y = 164f), drifts = 5f),
        Cloud(sprite = sheet["cloud_2"], at = Offset(x = 300f, y = 124f), drifts = 8f),
        Cloud(sprite = sheet["cloud_3"], at = Offset(x = 560f, y = 92f), drifts = 11f),
    )

    /**
     * @param x how far along the cat is.
     * @param seconds moves the clouds, which nobody chases.
     */
    fun DrawScope.draw(area: Rect, x: Float, seconds: Float) {
        if (area.top < SKY_TOP) {
            drawRect(
                color = place.skyColour,
                topLeft = area.topLeft,
                size = Size(width = area.width, height = SKY_TOP - area.top + 1),
            )
        }
        drawStrip(area = area, strip = sky, from = 0f, y = SKY_TOP)
        if (stars != null) drawStrip(area = area, strip = stars, from = 0f, y = STARS_TOP)
        val sunAt = Offset(
            x = SUN_LEFT,
            y = SUN_DOWN - sun.size.height * PIXEL / 2,
        )
        drawPixels(sheet = sheet, sprite = sun, at = sunAt, scale = PIXEL)
        for (cloud in clouds) drawCloud(cloud = cloud, area = area, x = x, seconds = seconds)
        drawStrip(area = area, strip = far, from = x * FAR_PACE, y = FAR_TOP)
        drawStrip(area = area, strip = town, from = x * TOWN_PACE, y = TOWN_TOP)
        val townEnds = TOWN_TOP + town.size.height * PIXEL
        if (area.bottom > townEnds) {
            drawRect(
                color = place.groundColour,
                topLeft = Offset(x = area.left, y = townEnds),
                size = Size(width = area.width, height = area.bottom - townEnds),
            )
        }
    }

    private fun DrawScope.drawCloud(cloud: Cloud, area: Rect, x: Float, seconds: Float) {
        val width = cloud.sprite.size.width * PIXEL
        val apart = maxOf(CLOUDS_APART, area.width + width)
        val gone = (cloud.at.x - x * CLOUD_PACE - seconds * cloud.drifts + width).mod(apart)
        val at = Offset(x = area.left + gone - width, y = cloud.at.y)
        drawPixels(sheet = sheet, sprite = cloud.sprite, at = at, scale = PIXEL)
    }

    // As many times as it takes to get from one side to the other.
    private fun DrawScope.drawStrip(area: Rect, strip: PixelSprite, from: Float, y: Float) {
        val width = strip.size.width * PIXEL
        var left = floor((area.left + from) / width) * width - from
        while (left < area.right) {
            drawPixels(sheet = sheet, sprite = strip, at = Offset(x = left, y = y), scale = PIXEL)
            left += width
        }
    }

    private class Cloud(val sprite: PixelSprite, val at: Offset, val drifts: Float)

    private companion object {
        const val SKY = "sky"
        const val STARS = "stars"
    }
}

// The colour each sky starts with, for a very tall screen.
private val PlaceDomain.skyColour: Color
    get() = when (this) {
        PlaceDomain.ROOFTOPS -> Color(0xFF3D3A78)
        PlaceDomain.GARDENS -> Color(0xFF4F9FD6)
        PlaceDomain.MARKET -> Color(0xFF141638)
        PlaceDomain.HARBOUR -> Color(0xFF2F6F8F)
        PlaceDomain.SNOW -> Color(0xFF5A5FA8)
    }

// The colour each town ends with, for a very wide one.
private val PlaceDomain.groundColour: Color
    get() = when (this) {
        PlaceDomain.ROOFTOPS -> Color(0xFFC99DC2)
        PlaceDomain.GARDENS -> Color(0xFF9CC7A2)
        PlaceDomain.MARKET -> Color(0xFF523471)
        PlaceDomain.HARBOUR -> Color(0xFF87B2B4)
        PlaceDomain.SNOW -> Color(0xFFCBCAEA)
    }
