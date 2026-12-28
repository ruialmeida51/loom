package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import com.eyther.lumbridge.games.catrunner.domain.level.LevelBuilder
import com.eyther.lumbridge.games.catrunner.domain.level.LevelTuning
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.catrunner.presentation.board.CatDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.CatPose
import com.eyther.lumbridge.games.catrunner.presentation.board.PlaceDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.RoofDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.RunCamera
import com.eyther.lumbridge.games.catrunner.presentation.board.RunPictures
import com.eyther.lumbridge.games.catrunner.presentation.board.rememberPlaceSheet
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet

private val PictureArea = PlayArea(top = 0f, bottom = 190f)

// How far down the board this looks, and where along the first level.
private const val LOOKS_AT = 440f

/** The cat with something that is not its own, wherever it runs next. */
@Composable
internal fun RoofPicture(
    sheet: PixelSheet?,
    progress: CatProgressDomain,
    modifier: Modifier = Modifier,
) {
    val place = LevelTuning.placeOf(progress.level)
    val placeSheet = rememberPlaceSheet(place)
    val scene = remember(sheet, placeSheet, progress.level, progress.runner, progress.worn) {
        if (sheet == null || placeSheet == null) return@remember null
        FrontScene(
            run = EscapeRun(LevelBuilder(progress.level).build()),
            pictures = RunPictures(things = sheet, place = placeSheet),
            cat = CatDrawing(sheet = sheet, runner = progress.runner, worn = progress.worn),
        )
    }
    BoardPicture(modifier = modifier, playArea = PictureArea) { area ->
        if (scene != null) with(scene) { draw(area) }
    }
}

private class FrontScene(
    private val run: EscapeRun,
    private val pictures: RunPictures,
    private val cat: CatDrawing,
) {
    private val camera = RunCamera()
    private val backdrop = PlaceDrawing(sheet = pictures.place, place = run.level.place)
    private val roofs = RoofDrawing(pictures)

    fun DrawScope.draw(area: Rect) = translate(top = -LOOKS_AT) {
        val shown = area.translate(translateX = 0f, translateY = LOOKS_AT)
        camera.lookAt(area = shown, isHome = false)
        with(backdrop) { draw(area = shown, camera = camera, seconds = 0f) }
        with(roofs) { draw(run = run, camera = camera, area = shown, seconds = 0f) }
        with(pictures) {
            draw(name = "fatima_0", at = camera.spot(x = -44f, height = 0f))
            draw(name = "golden", at = camera.spot(x = 108f, height = 58f))
            draw(name = "pigeon_0", at = camera.spot(x = 150f, height = 0f), flip = true)
        }
        with(cat) {
            draw(
                at = camera.spot(x = 42f, height = 34f),
                pose = CatPose.RISE,
                carries = run.level.loot,
            )
        }
    }
}
