package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.common.presentation.sprites.rememberPixelSheet

private const val FOLDER = "files/pixels"

// How large one pixel of a drawing is on the board, which is 270 of them across.
internal const val PIXEL = 390f / 270

/** The cats and everything they meet. Null while it loads. */
@Composable
fun rememberCatSheet(): PixelSheet? = rememberPixelSheet("$FOLDER/cat", Res::readBytes)

/** What is behind them and under their feet. */
@Composable
internal fun rememberPlaceSheet(place: PlaceDomain): PixelSheet? =
    rememberPixelSheet("$FOLDER/${place.name.lowercase()}", Res::readBytes)

/**
 * All the drawings of one run.
 *
 * @param things are the same everywhere.
 * @param place are those of where it is.
 */
@Immutable
internal class RunPictures(val things: PixelSheet, val place: PixelSheet) {

    /** One of the [things], as large as everything else on the board. */
    fun DrawScope.draw(
        name: String,
        at: Offset,
        scale: Float = PIXEL,
        turn: Float = 0f,
        alpha: Float = 1f,
        flip: Boolean = false,
        tint: Color? = null,
    ) = drawPixels(
        sheet = things,
        sprite = things[name],
        at = at,
        scale = scale,
        turn = turn,
        alpha = alpha,
        flip = flip,
        tint = tint,
    )
}

internal val PlaceDomain.cardName: String get() = "card_${name.lowercase()}"

internal val LootDomain.spriteName: String get() = "loot_${name.lowercase()}"

internal val PowerDomain.spriteName: String get() = "power_${name.lowercase()}"

internal val DisguiseDomain.spriteName: String get() = "worn_${name.lowercase()}"

internal val RunnerDomain.spriteName: String get() = name.lowercase()
