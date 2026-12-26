package com.eyther.lumbridge.core.presentation.components.icon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.icon_add
import com.eyther.lumbridge.core.generated.resources.icon_bell
import com.eyther.lumbridge.core.generated.resources.icon_bills
import com.eyther.lumbridge.core.generated.resources.icon_calendar
import com.eyther.lumbridge.core.generated.resources.icon_call
import com.eyther.lumbridge.core.generated.resources.icon_camera
import com.eyther.lumbridge.core.generated.resources.icon_cart
import com.eyther.lumbridge.core.generated.resources.icon_close
import com.eyther.lumbridge.core.generated.resources.icon_delete
import com.eyther.lumbridge.core.generated.resources.icon_document
import com.eyther.lumbridge.core.generated.resources.icon_done
import com.eyther.lumbridge.core.generated.resources.icon_edit
import com.eyther.lumbridge.core.generated.resources.icon_expand
import com.eyther.lumbridge.core.generated.resources.icon_feed
import com.eyther.lumbridge.core.generated.resources.icon_food_drink
import com.eyther.lumbridge.core.generated.resources.icon_games
import com.eyther.lumbridge.core.generated.resources.icon_gift
import com.eyther.lumbridge.core.generated.resources.icon_grip
import com.eyther.lumbridge.core.generated.resources.icon_health
import com.eyther.lumbridge.core.generated.resources.icon_hide
import com.eyther.lumbridge.core.generated.resources.icon_home
import com.eyther.lumbridge.core.generated.resources.icon_household
import com.eyther.lumbridge.core.generated.resources.icon_key
import com.eyther.lumbridge.core.generated.resources.icon_language
import com.eyther.lumbridge.core.generated.resources.icon_log_out
import com.eyther.lumbridge.core.generated.resources.icon_money
import com.eyther.lumbridge.core.generated.resources.icon_moon
import com.eyther.lumbridge.core.generated.resources.icon_more
import com.eyther.lumbridge.core.generated.resources.icon_music
import com.eyther.lumbridge.core.generated.resources.icon_next
import com.eyther.lumbridge.core.generated.resources.icon_person
import com.eyther.lumbridge.core.generated.resources.icon_pets
import com.eyther.lumbridge.core.generated.resources.icon_photo
import com.eyther.lumbridge.core.generated.resources.icon_previous
import com.eyther.lumbridge.core.generated.resources.icon_privacy
import com.eyther.lumbridge.core.generated.resources.icon_private
import com.eyther.lumbridge.core.generated.resources.icon_produce
import com.eyther.lumbridge.core.generated.resources.icon_remove_one
import com.eyther.lumbridge.core.generated.resources.icon_repairs
import com.eyther.lumbridge.core.generated.resources.icon_repeat
import com.eyther.lumbridge.core.generated.resources.icon_search
import com.eyther.lumbridge.core.generated.resources.icon_server
import com.eyther.lumbridge.core.generated.resources.icon_settings
import com.eyther.lumbridge.core.generated.resources.icon_share
import com.eyther.lumbridge.core.generated.resources.icon_shopping
import com.eyther.lumbridge.core.generated.resources.icon_shuffle
import com.eyther.lumbridge.core.generated.resources.icon_sound
import com.eyther.lumbridge.core.generated.resources.icon_star
import com.eyther.lumbridge.core.generated.resources.icon_tasks
import com.eyther.lumbridge.core.generated.resources.icon_time
import com.eyther.lumbridge.core.generated.resources.icon_tip
import com.eyther.lumbridge.core.generated.resources.icon_travel
import com.eyther.lumbridge.core.generated.resources.icon_trophy
import com.eyther.lumbridge.core.generated.resources.icon_undo
import com.eyther.lumbridge.core.generated.resources.icon_visible
import com.eyther.lumbridge.core.generated.resources.icon_wifi
import org.jetbrains.compose.resources.stringResource

@Composable
fun LoomIcon(
    glyph: Glyph,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    decorative: Boolean = false,
) {
    val iconLabel = stringResource(
        when (glyph) {
            Glyph.HOUSEHOLD -> Res.string.icon_household
            Glyph.HOME -> Res.string.icon_home
            Glyph.FEED -> Res.string.icon_feed
            Glyph.PHOTO -> Res.string.icon_photo
            Glyph.CALENDAR -> Res.string.icon_calendar
            Glyph.SHOPPING -> Res.string.icon_shopping
            Glyph.MONEY -> Res.string.icon_money
            Glyph.BELL -> Res.string.icon_bell
            Glyph.TASKS -> Res.string.icon_tasks
            Glyph.SETTINGS -> Res.string.icon_settings
            Glyph.PERSON -> Res.string.icon_person
            Glyph.SHIELD -> Res.string.icon_privacy
            Glyph.PLUS -> Res.string.icon_add
            Glyph.ARROW -> Res.string.icon_next
            Glyph.CHECK -> Res.string.icon_done
            Glyph.STAR -> Res.string.icon_star
            Glyph.DELETE -> Res.string.icon_delete
            Glyph.LOG_OUT -> Res.string.icon_log_out
            Glyph.CHEVRON_DOWN -> Res.string.icon_expand
            Glyph.CHEVRON_RIGHT -> Res.string.icon_next
            Glyph.CHEVRON_LEFT -> Res.string.icon_previous
            Glyph.CART -> Res.string.icon_cart
            Glyph.LEAF -> Res.string.icon_produce
            Glyph.GIFT -> Res.string.icon_gift
            Glyph.PLANE -> Res.string.icon_travel
            Glyph.PAW -> Res.string.icon_pets
            Glyph.HEART -> Res.string.icon_health
            Glyph.EDIT -> Res.string.icon_edit
            Glyph.REPEAT -> Res.string.icon_repeat
            Glyph.GLOBE -> Res.string.icon_language
            Glyph.SHARE -> Res.string.icon_share
            Glyph.BOLT -> Res.string.icon_bills
            Glyph.CUP -> Res.string.icon_food_drink
            Glyph.GRIP -> Res.string.icon_grip
            Glyph.MORE -> Res.string.icon_more
            Glyph.DOCUMENT -> Res.string.icon_document
            Glyph.MOON -> Res.string.icon_moon
            Glyph.KEY -> Res.string.icon_key
            Glyph.SERVER -> Res.string.icon_server
            Glyph.CAMERA -> Res.string.icon_camera
            Glyph.WIFI -> Res.string.icon_wifi
            Glyph.WRENCH -> Res.string.icon_repairs
            Glyph.LOCK -> Res.string.icon_private
            Glyph.EYE -> Res.string.icon_visible
            Glyph.SHUFFLE -> Res.string.icon_shuffle
            Glyph.CLOCK -> Res.string.icon_time
            Glyph.BULB -> Res.string.icon_tip
            Glyph.MINUS -> Res.string.icon_remove_one
            Glyph.PHONE -> Res.string.icon_call
            Glyph.GAMEPAD -> Res.string.icon_games
            Glyph.EYE_OFF -> Res.string.icon_hide
            Glyph.TROPHY -> Res.string.icon_trophy
            Glyph.SOUND, Glyph.SOUND_OFF -> Res.string.icon_sound
            Glyph.MUSIC, Glyph.MUSIC_OFF -> Res.string.icon_music
            Glyph.CLOSE -> Res.string.icon_close
            Glyph.UNDO -> Res.string.icon_undo
            Glyph.SEARCH -> Res.string.icon_search
        },
    )
    Canvas(
        modifier
            .size(23.dp)
            .then(
                if (decorative) Modifier
                else
                    Modifier.semantics {
                        contentDescription = iconLabel
                    },
            ),
    ) {
        val s = size.width / 24f
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(
                tint,
                Offset(x1 * s, y1 * s),
                Offset(x2 * s, y2 * s),
                1.7f * s,
                StrokeCap.Round,
            )
        when (glyph) {
            Glyph.DOCUMENT -> {
                val page = Path().apply {
                    moveTo(14f * s, 3f * s)
                    lineTo(5f * s, 3f * s)
                    lineTo(5f * s, 21f * s)
                    lineTo(19f * s, 21f * s)
                    lineTo(19f * s, 8f * s)
                    close()
                }
                drawPath(page, tint, style = Stroke(1.7f * s, join = StrokeJoin.Round))
                line(9f, 12f, 15f, 12f)
                line(9f, 16f, 15f, 16f)
            }
            Glyph.MOON -> {
                val moon = Path().apply {
                    moveTo(20f * s, 14f * s)
                    cubicTo(13f * s, 17f * s, 7f * s, 11f * s, 10f * s, 4f * s)
                    cubicTo(1f * s, 7f * s, 2f * s, 20f * s, 12f * s, 21f * s)
                    cubicTo(16f * s, 21f * s, 19f * s, 18f * s, 20f * s, 14f * s)
                    close()
                }
                drawPath(moon, tint, style = Stroke(1.7f * s, join = StrokeJoin.Round))
            }
            Glyph.KEY -> {
                drawCircle(tint, 4f * s, Offset(8f * s, 16f * s), style = Stroke(1.7f * s))
                line(11f, 13f, 20f, 4f)
                line(16f, 8f, 19f, 11f)
            }
            Glyph.SERVER ->
                listOf(4f, 13f).forEach { y ->
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(4f * s, y * s),
                        size = Size(16f * s, 7f * s),
                        cornerRadius = CornerRadius(2f * s),
                        style = Stroke(1.7f * s),
                    )
                    drawCircle(tint, 1f * s, Offset(8f * s, (y + 3.5f) * s))
                }
            Glyph.CAMERA -> {
                val body = Path().apply {
                    moveTo(4f * s, 8f * s)
                    lineTo(8f * s, 8f * s)
                    lineTo(10f * s, 5f * s)
                    lineTo(14f * s, 5f * s)
                    lineTo(16f * s, 8f * s)
                    lineTo(20f * s, 8f * s)
                    lineTo(20f * s, 19f * s)
                    lineTo(4f * s, 19f * s)
                    close()
                }
                drawPath(body, tint, style = Stroke(1.7f * s, join = StrokeJoin.Round))
                drawCircle(tint, 3.5f * s, Offset(12f * s, 13f * s), style = Stroke(1.7f * s))
            }
            Glyph.MORE ->
                listOf(5f, 12f, 19f).forEach { y ->
                    drawCircle(tint, 1.7f * s, Offset(12f * s, y * s))
                }
            Glyph.GRIP -> {
                listOf(6f, 12f, 18f).forEach { y ->
                    drawCircle(tint, 1.7f * s, Offset(9f * s, y * s))
                    drawCircle(tint, 1.7f * s, Offset(15f * s, y * s))
                }
            }
            Glyph.STAR -> {
                val star = Path().apply {
                    moveTo(12f * s, 3f * s)
                    lineTo(14.8f * s, 8.7f * s)
                    lineTo(21f * s, 9.6f * s)
                    lineTo(16.5f * s, 14f * s)
                    lineTo(17.6f * s, 20.2f * s)
                    lineTo(12f * s, 17.2f * s)
                    lineTo(6.4f * s, 20.2f * s)
                    lineTo(7.5f * s, 14f * s)
                    lineTo(3f * s, 9.6f * s)
                    lineTo(9.2f * s, 8.7f * s)
                    close()
                }
                drawPath(star, tint, style = Stroke(1.7f * s))
            }
            Glyph.PERSON -> {
                drawCircle(
                    tint,
                    radius = 4f * s,
                    center = Offset(12f * s, 7f * s),
                    style = Stroke(1.7f * s),
                )
                drawArc(
                    tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(4f * s, 14f * s),
                    size = Size(16f * s, 14f * s),
                    style = Stroke(1.7f * s),
                )
            }
            Glyph.SHIELD -> {
                val outline = Path().apply {
                    moveTo(12f * s, 3f * s)
                    lineTo(20f * s, 6f * s)
                    lineTo(19f * s, 14f * s)
                    quadraticTo(17f * s, 19f * s, 12f * s, 22f * s)
                    quadraticTo(7f * s, 19f * s, 5f * s, 14f * s)
                    lineTo(4f * s, 6f * s)
                    close()
                }
                drawPath(outline, tint, style = Stroke(1.7f * s))
            }
            Glyph.CHEVRON_DOWN -> {
                line(7f, 10f, 12f, 15f)
                line(12f, 15f, 17f, 10f)
            }
            Glyph.REPEAT -> {
                // Two arrows chasing each other round a ring.
                listOf(-170f, 10f).forEach { start ->
                    drawArc(
                        tint,
                        startAngle = start,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = Offset(4.5f * s, 4.5f * s),
                        size = Size(15f * s, 15f * s),
                        style = Stroke(1.7f * s, cap = StrokeCap.Round),
                    )
                }
                line(20f, 4f, 20f, 8.5f)
                line(20f, 8.5f, 15.5f, 8.5f)
                line(4f, 20f, 4f, 15.5f)
                line(4f, 15.5f, 8.5f, 15.5f)
            }
            Glyph.EDIT -> {
                // A pencil: barrel, tip and the eraser band.
                line(4f, 20f, 5f, 15f)
                line(4f, 20f, 9f, 19f)
                line(5f, 15f, 16f, 4f)
                line(9f, 19f, 20f, 8f)
                line(16f, 4f, 20f, 8f)
                line(13f, 7f, 17f, 11f)
            }
            Glyph.CHEVRON_RIGHT -> {
                line(10f, 7f, 15f, 12f)
                line(15f, 12f, 10f, 17f)
            }
            Glyph.CHEVRON_LEFT -> {
                line(14f, 7f, 9f, 12f)
                line(9f, 12f, 14f, 17f)
            }
            Glyph.LOG_OUT -> {
                line(10f, 4f, 4f, 4f)
                line(4f, 4f, 4f, 20f)
                line(4f, 20f, 10f, 20f)
                line(10f, 12f, 21f, 12f)
                line(17f, 8f, 21f, 12f)
                line(21f, 12f, 17f, 16f)
            }
            Glyph.DELETE -> {
                line(5f, 6f, 19f, 6f)
                line(9f, 3f, 15f, 3f)
                line(7f, 9f, 8f, 21f)
                line(8f, 21f, 16f, 21f)
                line(16f, 21f, 17f, 9f)
                line(10f, 10f, 10f, 17f)
                line(14f, 10f, 14f, 17f)
            }
            Glyph.HOUSEHOLD -> {
                // Two housemates: one in front, one peeking from behind on the right.
                drawCircle(
                    tint,
                    radius = 3.2f * s,
                    center = Offset(9f * s, 8f * s),
                    style = Stroke(1.7f * s),
                )
                drawArc(
                    tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(2.5f * s, 14.5f * s),
                    size = Size(13f * s, 13f * s),
                    style = Stroke(1.7f * s),
                )
                drawCircle(
                    tint,
                    radius = 2.6f * s,
                    center = Offset(16.5f * s, 7f * s),
                    style = Stroke(1.7f * s),
                )
                drawArc(
                    tint,
                    startAngle = 285f,
                    sweepAngle = 75f,
                    useCenter = false,
                    topLeft = Offset(12f * s, 13f * s),
                    size = Size(10f * s, 12f * s),
                    style = Stroke(1.7f * s),
                )
            }
            Glyph.HOME -> {
                line(3f, 11f, 12f, 3f)
                line(12f, 3f, 21f, 11f)
                line(5f, 10f, 5f, 21f)
                line(5f, 21f, 19f, 21f)
                line(19f, 21f, 19f, 10f)
                line(10f, 21f, 10f, 14f)
                line(10f, 14f, 14f, 14f)
                line(14f, 14f, 14f, 21f)
            }
            Glyph.SHOPPING -> {
                drawRoundRect(
                    tint,
                    Offset(4 * s, 7 * s),
                    Size(16 * s, 14 * s),
                    androidx.compose.ui.geometry.CornerRadius(2 * s),
                    style = Stroke(1.7f * s),
                )
                drawArc(
                    tint,
                    180f,
                    180f,
                    false,
                    Offset(8 * s, 2 * s),
                    Size(8 * s, 10 * s),
                    style = Stroke(1.7f * s),
                )
            }
            Glyph.CALENDAR -> {
                drawRoundRect(
                    tint,
                    Offset(3 * s, 5 * s),
                    Size(18 * s, 16 * s),
                    androidx.compose.ui.geometry.CornerRadius(2 * s),
                    style = Stroke(1.7f * s),
                )
                line(3f, 10f, 21f, 10f)
                line(8f, 3f, 8f, 7f)
                line(16f, 3f, 16f, 7f)
            }
            Glyph.PHOTO -> {
                drawRoundRect(
                    tint,
                    Offset(3 * s, 3 * s),
                    Size(18 * s, 18 * s),
                    androidx.compose.ui.geometry.CornerRadius(2 * s),
                    style = Stroke(1.7f * s),
                )
                drawCircle(tint, 1.5f * s, Offset(8 * s, 8 * s))
                line(4f, 18f, 10f, 12f)
                line(10f, 12f, 14f, 16f)
                line(14f, 16f, 17f, 13f)
                line(17f, 13f, 21f, 17f)
            }
            Glyph.FEED -> {
                drawCircle(tint, 1.5f * s, Offset(5 * s, 19 * s))
                drawArc(
                    tint,
                    -90f,
                    90f,
                    false,
                    Offset(-3 * s, 11 * s),
                    Size(16 * s, 16 * s),
                    style = Stroke(1.7f * s),
                )
                drawArc(
                    tint,
                    -90f,
                    90f,
                    false,
                    Offset(-9 * s, 5 * s),
                    Size(28 * s, 28 * s),
                    style = Stroke(1.7f * s),
                )
            }
            Glyph.MONEY -> {
                drawRoundRect(
                    tint,
                    Offset(3 * s, 5 * s),
                    Size(18 * s, 15 * s),
                    androidx.compose.ui.geometry.CornerRadius(3 * s),
                    style = Stroke(1.7f * s),
                )
                line(3f, 10f, 21f, 10f)
                line(15f, 15f, 18f, 15f)
            }
            Glyph.TASKS -> {
                listOf(6f, 12f, 18f).forEach { y ->
                    line(3f, y, 5f, y + 2f)
                    line(5f, y + 2f, 8f, y - 2f)
                    line(11f, y, 21f, y)
                }
            }
            Glyph.BELL -> {
                val p = Path().apply {
                    moveTo(5 * s, 17 * s)
                    lineTo(7 * s, 14 * s)
                    lineTo(7 * s, 9 * s)
                    cubicTo(7 * s, 2 * s, 17 * s, 2 * s, 17 * s, 9 * s)
                    lineTo(17 * s, 14 * s)
                    lineTo(19 * s, 17 * s)
                    close()
                }
                drawPath(p, tint, style = Stroke(1.7f * s))
                drawArc(
                    tint,
                    0f,
                    180f,
                    false,
                    Offset(10 * s, 18 * s),
                    Size(4 * s, 4 * s),
                    style = Stroke(1.7f * s),
                )
            }
            Glyph.SETTINGS -> {
                drawCircle(tint, 7.5f * s, style = Stroke(1.7f * s))
                drawCircle(tint, 2.5f * s, style = Stroke(1.7f * s))
                line(12f, 2f, 12f, 5f)
                line(12f, 19f, 12f, 22f)
                line(2f, 12f, 5f, 12f)
                line(19f, 12f, 22f, 12f)
            }
            Glyph.PLUS -> {
                line(12f, 5f, 12f, 19f)
                line(5f, 12f, 19f, 12f)
            }
            Glyph.ARROW -> {
                line(5f, 12f, 19f, 12f)
                line(14f, 7f, 19f, 12f)
                line(19f, 12f, 14f, 17f)
            }
            Glyph.CHECK -> {
                line(5f, 12f, 10f, 17f)
                line(10f, 17f, 19f, 7f)
            }
            Glyph.BOLT -> {
                val bolt = Path().apply {
                    moveTo(13.5f * s, 2.5f * s)
                    lineTo(5f * s, 13.5f * s)
                    lineTo(11.5f * s, 13.5f * s)
                    lineTo(10.5f * s, 21.5f * s)
                    lineTo(19f * s, 10.5f * s)
                    lineTo(12.5f * s, 10.5f * s)
                    close()
                }
                drawPath(bolt, tint, style = Stroke(1.7f * s, join = StrokeJoin.Round))
            }
            Glyph.CUP -> {
                drawRoundRect(
                    tint,
                    topLeft = Offset(4f * s, 8f * s),
                    size = Size(12f * s, 12f * s),
                    cornerRadius = CornerRadius(3f * s),
                    style = Stroke(1.7f * s),
                )
                drawArc(
                    tint,
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(13f * s, 10f * s),
                    size = Size(7f * s, 6.5f * s),
                    style = Stroke(1.7f * s),
                )
                line(8f, 3f, 8f, 5f)
                line(12f, 3f, 12f, 5f)
            }
            Glyph.CART -> {
                line(2f, 4f, 5f, 4f)
                line(5f, 4f, 7.5f, 15f)
                line(7.5f, 15f, 18f, 15f)
                line(18f, 15f, 20.5f, 7f)
                line(20.5f, 7f, 6f, 7f)
                drawCircle(tint, 1.5f * s, Offset(9 * s, 19.5f * s))
                drawCircle(tint, 1.5f * s, Offset(17 * s, 19.5f * s))
            }
            Glyph.LEAF -> {
                val leaf = Path().apply {
                    moveTo(5 * s, 19 * s)
                    cubicTo(4 * s, 10 * s, 10 * s, 4 * s, 20 * s, 4 * s)
                    cubicTo(20 * s, 14 * s, 14 * s, 20 * s, 5 * s, 19 * s)
                    close()
                }
                drawPath(leaf, tint, style = Stroke(1.7f * s))
                line(5f, 19f, 14f, 10f)
            }
            Glyph.GIFT -> {
                drawRoundRect(
                    tint,
                    Offset(4 * s, 10 * s),
                    Size(16 * s, 11 * s),
                    androidx.compose.ui.geometry.CornerRadius(1.5f * s),
                    style = Stroke(1.7f * s),
                )
                line(3f, 7f, 21f, 7f)
                line(3f, 7f, 3f, 10f)
                line(21f, 7f, 21f, 10f)
                line(3f, 10f, 21f, 10f)
                line(12f, 7f, 12f, 21f)
                drawArc(
                    tint,
                    180f,
                    180f,
                    false,
                    Offset(7 * s, 3 * s),
                    Size(5 * s, 8 * s),
                    style = Stroke(1.7f * s),
                )
                drawArc(
                    tint,
                    180f,
                    180f,
                    false,
                    Offset(12 * s, 3 * s),
                    Size(5 * s, 8 * s),
                    style = Stroke(1.7f * s),
                )
            }
            Glyph.PLANE -> {
                val plane = Path().apply {
                    moveTo(2 * s, 13 * s)
                    lineTo(21 * s, 5 * s)
                    lineTo(16 * s, 20 * s)
                    lineTo(11 * s, 14 * s)
                    close()
                }
                drawPath(plane, tint, style = Stroke(1.7f * s))
                line(11f, 14f, 21f, 5f)
            }
            Glyph.PAW -> {
                drawCircle(tint, 1.8f * s, Offset(6 * s, 10 * s), style = Stroke(1.7f * s))
                drawCircle(tint, 1.8f * s, Offset(10 * s, 6 * s), style = Stroke(1.7f * s))
                drawCircle(tint, 1.8f * s, Offset(14 * s, 6 * s), style = Stroke(1.7f * s))
                drawCircle(tint, 1.8f * s, Offset(18 * s, 10 * s), style = Stroke(1.7f * s))
                drawOval(
                    tint,
                    Offset(7.5f * s, 12 * s),
                    Size(9 * s, 8 * s),
                    style = Stroke(1.7f * s),
                )
            }
            Glyph.WIFI -> {
                listOf(4f, 8f, 12f).forEach { reach ->
                    drawArc(
                        color = tint,
                        startAngle = 225f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset((12f - reach) * s, (18f - reach) * s),
                        size = Size(2 * reach * s, 2 * reach * s),
                        style = Stroke(1.7f * s, cap = StrokeCap.Round),
                    )
                }
                drawCircle(tint, 1.2f * s, Offset(12 * s, 18 * s))
            }
            Glyph.WRENCH -> {
                val wrench = Path().apply {
                    moveTo(14.5f * s, 6.5f * s)
                    cubicTo(14.5f * s, 4.5f * s, 16.5f * s, 3 * s, 19 * s, 3.5f * s)
                    lineTo(16.5f * s, 6 * s)
                    lineTo(18 * s, 7.5f * s)
                    lineTo(20.5f * s, 5 * s)
                    cubicTo(21 * s, 8.5f * s, 18.5f * s, 10.5f * s, 15.5f * s, 9.8f * s)
                    lineTo(7.2f * s, 19.6f * s)
                    cubicTo(5 * s, 21.6f * s, 2.4f * s, 19 * s, 4.4f * s, 16.8f * s)
                    lineTo(14.2f * s, 8.5f * s)
                    close()
                }
                drawPath(wrench, tint, style = Stroke(1.7f * s))
            }
            Glyph.LOCK -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(5 * s, 10.5f * s),
                    size = Size(14 * s, 10 * s),
                    cornerRadius = CornerRadius(3 * s),
                    style = Stroke(1.7f * s),
                )
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(8 * s, 3.5f * s),
                    size = Size(8 * s, 8 * s),
                    style = Stroke(1.7f * s),
                )
                line(8f, 7.5f, 8f, 10.5f)
                line(16f, 7.5f, 16f, 10.5f)
            }
            Glyph.EYE, Glyph.EYE_OFF -> {
                val eye = Path().apply {
                    moveTo(2.5f * s, 12 * s)
                    cubicTo(6 * s, 4.5f * s, 18 * s, 4.5f * s, 21.5f * s, 12 * s)
                    cubicTo(18 * s, 19.5f * s, 6 * s, 19.5f * s, 2.5f * s, 12 * s)
                    close()
                }
                drawPath(eye, tint, style = Stroke(1.7f * s))
                drawCircle(tint, 3 * s, Offset(12 * s, 12 * s), style = Stroke(1.7f * s))
                if (glyph == Glyph.EYE_OFF) line(4.5f, 20f, 19.5f, 4f)
            }
            Glyph.SHUFFLE -> {
                line(3f, 6.5f, 7f, 6.5f)
                line(7f, 6.5f, 16f, 17.5f)
                line(16f, 17.5f, 20.5f, 17.5f)
                line(3f, 17.5f, 7f, 17.5f)
                line(7f, 17.5f, 10f, 13.8f)
                line(13f, 10.2f, 16f, 6.5f)
                line(16f, 6.5f, 20.5f, 6.5f)
                line(18f, 4f, 20.5f, 6.5f)
                line(18f, 9f, 20.5f, 6.5f)
                line(18f, 15f, 20.5f, 17.5f)
                line(18f, 20f, 20.5f, 17.5f)
            }
            Glyph.CLOCK -> {
                drawCircle(tint, 8.5f * s, Offset(12 * s, 12 * s), style = Stroke(1.7f * s))
                line(12f, 7f, 12f, 12f)
                line(12f, 12f, 15.5f, 14f)
            }
            Glyph.BULB -> {
                drawArc(
                    color = tint,
                    startAngle = 130f,
                    sweepAngle = 280f,
                    useCenter = false,
                    topLeft = Offset(5.5f * s, 3 * s),
                    size = Size(13 * s, 13 * s),
                    style = Stroke(1.7f * s, cap = StrokeCap.Round),
                )
                line(8f, 14.5f, 9f, 17.5f)
                line(16f, 14.5f, 15f, 17.5f)
                line(9f, 17.5f, 15f, 17.5f)
                line(10f, 20.8f, 14f, 20.8f)
            }
            Glyph.MINUS -> line(5f, 12f, 19f, 12f)
            Glyph.SEARCH -> {
                drawCircle(tint, 6.5f * s, Offset(10.5f * s, 10.5f * s), style = Stroke(1.7f * s))
                line(15.4f, 15.4f, 20.5f, 20.5f)
            }
            Glyph.CLOSE -> {
                line(6f, 6f, 18f, 18f)
                line(18f, 6f, 6f, 18f)
            }
            Glyph.PHONE -> {
                val receiver = Path().apply {
                    moveTo(5 * s, 4 * s)
                    lineTo(9 * s, 4 * s)
                    lineTo(10.5f * s, 8.5f * s)
                    lineTo(8 * s, 10.5f * s)
                    cubicTo(9 * s, 13 * s, 11 * s, 15 * s, 13.5f * s, 16 * s)
                    lineTo(15.5f * s, 13.5f * s)
                    lineTo(20 * s, 15 * s)
                    lineTo(20 * s, 19 * s)
                    cubicTo(12 * s, 21.5f * s, 2.5f * s, 12 * s, 5 * s, 4 * s)
                    close()
                }
                drawPath(receiver, tint, style = Stroke(1.7f * s))
            }
            Glyph.GLOBE -> {
                drawCircle(tint, 8.5f * s, Offset(12 * s, 12 * s), style = Stroke(1.7f * s))
                drawOval(
                    tint,
                    Offset(8 * s, 3.5f * s),
                    Size(8 * s, 17 * s),
                    style = Stroke(1.7f * s),
                )
                line(3.5f, 12f, 20.5f, 12f)
            }
            Glyph.SHARE -> {
                drawCircle(tint, 2.6f * s, Offset(18 * s, 5.5f * s), style = Stroke(1.7f * s))
                drawCircle(tint, 2.6f * s, Offset(6 * s, 12 * s), style = Stroke(1.7f * s))
                drawCircle(tint, 2.6f * s, Offset(18 * s, 18.5f * s), style = Stroke(1.7f * s))
                line(8.3f, 10.7f, 15.7f, 6.8f)
                line(8.3f, 13.3f, 15.7f, 17.2f)
            }
            Glyph.GAMEPAD -> {
                drawRoundRect(
                    tint,
                    Offset(2.5f * s, 7 * s),
                    Size(19 * s, 11 * s),
                    CornerRadius(5.5f * s),
                    style = Stroke(1.7f * s),
                )
                line(5.8f, 12.5f, 10.2f, 12.5f)
                line(8f, 10.3f, 8f, 14.7f)
                drawCircle(tint, 1.1f * s, Offset(15 * s, 13.8f * s))
                drawCircle(tint, 1.1f * s, Offset(17.6f * s, 11.2f * s))
            }
            Glyph.TROPHY -> {
                val cup = Path().apply {
                    moveTo(7 * s, 4 * s)
                    lineTo(17 * s, 4 * s)
                    lineTo(17 * s, 9 * s)
                    cubicTo(17 * s, 15.5f * s, 7 * s, 15.5f * s, 7 * s, 9 * s)
                    close()
                    moveTo(7 * s, 6 * s)
                    lineTo(3.5f * s, 6 * s)
                    cubicTo(3.5f * s, 9.5f * s, 5 * s, 10.8f * s, 7.4f * s, 11 * s)
                    moveTo(17 * s, 6 * s)
                    lineTo(20.5f * s, 6 * s)
                    cubicTo(20.5f * s, 9.5f * s, 19 * s, 10.8f * s, 16.6f * s, 11 * s)
                }
                drawPath(cup, tint, style = Stroke(1.7f * s))
                line(12f, 14f, 12f, 19.5f)
                line(8f, 20f, 16f, 20f)
            }
            Glyph.MUSIC, Glyph.MUSIC_OFF -> {
                drawCircle(tint, 2.6f * s, Offset(7f * s, 17.5f * s), style = Stroke(1.7f * s))
                drawCircle(tint, 2.6f * s, Offset(17f * s, 15.5f * s), style = Stroke(1.7f * s))
                line(9.6f, 17.5f, 9.6f, 6.5f)
                line(19.6f, 15.5f, 19.6f, 4.5f)
                line(9.6f, 6.5f, 19.6f, 4.5f)
                if (glyph == Glyph.MUSIC_OFF) line(3.5f, 3.5f, 20.5f, 20.5f)
            }
            Glyph.SOUND, Glyph.SOUND_OFF -> {
                val speaker = Path().apply {
                    moveTo(3.5f * s, 9.5f * s)
                    lineTo(7 * s, 9.5f * s)
                    lineTo(12 * s, 5 * s)
                    lineTo(12 * s, 19 * s)
                    lineTo(7 * s, 14.5f * s)
                    lineTo(3.5f * s, 14.5f * s)
                    close()
                }
                drawPath(speaker, tint, style = Stroke(1.7f * s))
                if (glyph == Glyph.SOUND_OFF) {
                    line(15.5f, 9.5f, 20.5f, 14.5f)
                    line(20.5f, 9.5f, 15.5f, 14.5f)
                } else {
                    for (reach in listOf(3.5f, 7f)) {
                        drawArc(
                            color = tint,
                            startAngle = -45f,
                            sweepAngle = 90f,
                            useCenter = false,
                            topLeft = Offset((12 - reach + 1) * s, (12 - reach) * s),
                            size = Size(2 * reach * s, 2 * reach * s),
                            style = Stroke(width = 1.7f * s, cap = StrokeCap.Round),
                        )
                    }
                }
            }
            Glyph.UNDO -> {
                val back = Path().apply {
                    moveTo(4 * s, 9 * s)
                    lineTo(14.5f * s, 9 * s)
                    cubicTo(21.5f * s, 9 * s, 21.5f * s, 19.5f * s, 14.5f * s, 19.5f * s)
                    lineTo(9 * s, 19.5f * s)
                }
                drawPath(back, tint, style = Stroke(1.7f * s, cap = StrokeCap.Round))
                line(4f, 9f, 8.5f, 4.5f)
                line(4f, 9f, 8.5f, 13.5f)
            }
            Glyph.HEART -> {
                val heart = Path().apply {
                    moveTo(12 * s, 20 * s)
                    cubicTo(4 * s, 14 * s, 2 * s, 10 * s, 4 * s, 7 * s)
                    cubicTo(6 * s, 4 * s, 10 * s, 4 * s, 12 * s, 8 * s)
                    cubicTo(14 * s, 4 * s, 18 * s, 4 * s, 20 * s, 7 * s)
                    cubicTo(22 * s, 10 * s, 20 * s, 14 * s, 12 * s, 20 * s)
                    close()
                }
                drawPath(heart, tint, style = Stroke(1.7f * s))
            }
        }
    }
}
