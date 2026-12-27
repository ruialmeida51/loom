package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.presentation.board.CatDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.CatPose
import com.eyther.lumbridge.games.catrunner.presentation.board.PlaceDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.RoofDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.RunCamera
import com.eyther.lumbridge.games.catrunner.presentation.board.RunPictures
import com.eyther.lumbridge.games.catrunner.presentation.board.rememberPlaceSheet
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet

private val PictureArea = PlayArea(top = 0f, bottom = 190f)

// How far down the board this looks.
private const val LOOKS_AT = 452f
private const val ALONG = 900f
private val Roofs = listOf(
    RoofDomain(x = ALONG - 400f, width = 520f, y = 0f, seed = 0),
    RoofDomain(x = ALONG + 210f, width = 700f, y = -14f, seed = 4),
)

/** The cat with a stolen fish, on its way over the roofs of wherever it runs next. */
@Composable
internal fun RoofPicture(
    sheet: PixelSheet?,
    progress: CatProgressDomain,
    modifier: Modifier = Modifier,
) {
    val place = progress.place
    val placeSheet = rememberPlaceSheet(place)
    val letters = rememberBoardLetters()
    val scene = remember(sheet, placeSheet, letters, progress.runner, progress.worn) {
        if (sheet == null || placeSheet == null) return@remember null
        val pictures = RunPictures(things = sheet, place = placeSheet)
        FrontScene(
            pictures = pictures,
            backdrop = PlaceDrawing(sheet = placeSheet, place = place),
            roofs = RoofDrawing(pictures = pictures, letters = letters) { emptyList() },
            cat = CatDrawing(
                sheet = sheet,
                runner = progress.runner,
                worn = progress.worn,
            ),
        )
    }
    BoardPicture(modifier = modifier, playArea = PictureArea) { area ->
        if (scene != null) with(scene) { draw(area) }
    }
}

private class FrontScene(
    private val pictures: RunPictures,
    private val backdrop: PlaceDrawing,
    private val roofs: RoofDrawing,
    private val cat: CatDrawing,
) {
    private val camera = RunCamera().apply { follow(ALONG) }

    fun DrawScope.draw(area: Rect) = translate(top = -LOOKS_AT) {
        val shown = area.translate(translateX = 0f, translateY = LOOKS_AT)
        with(backdrop) { draw(area = shown, x = ALONG, seconds = 0f) }
        for (roof in Roofs) with(roofs) { draw(roof, camera, shown, seconds = 0f) }
        with(pictures) {
            draw(name = "loot_vase", at = camera.spot(x = ALONG - 66, y = 0f))
            draw(name = "loot_urn", at = camera.spot(x = ALONG - 24, y = 0f))
            draw(name = "pigeon_0", at = camera.spot(x = ALONG + 262, y = -14f), flip = true)
        }
        val leap = camera.spot(x = ALONG + 146, y = -52f)
        with(cat) { draw(at = leap, pose = CatPose.RISE) }
    }
}
