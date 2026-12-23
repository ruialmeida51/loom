package com.eyther.lumbridge.games.quietcolours.data

import com.eyther.lumbridge.games.quietcolours.data.fixtures.GameSaveFixture
import com.eyther.lumbridge.games.quietcolours.data.fixtures.TwoSquares
import com.eyther.lumbridge.games.quietcolours.data.local.LocalPaintingProgressDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetGalleryStreamUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPaintingsStreamUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPatternUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.SavePaintingUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class GalleryTest {
    private val progress = LocalPaintingProgressDataSource(gameSaveDataSource = GameSaveFixture())
    private val savePainting = SavePaintingUseCase(paintingProgressDataSource = progress)
    private val getGallery = GetGalleryStreamUseCase(
        pictureDataSource = TwoSquares,
        paintingProgressDataSource = progress,
        getPaintingsStreamUseCase = GetPaintingsStreamUseCase(
            pieceMapDataSource = TwoSquares,
            paintingProgressDataSource = progress,
        ),
    )

    @Test
    fun aPatternInBetweenDoesNotLoseThePictureLeftOff() = runTest {
        val (first, second) = TwoSquares.getPictures()
        assertEquals("first", getGallery().first().current.picture.id)

        savePainting(PaintingDomain(first, TwoSquares.getPieceMap(first), painted = listOf(0)))
        savePainting(PaintingDomain(second, TwoSquares.getPieceMap(second), painted = listOf(0)))
        val pattern = first.copy(id = GetPatternUseCase.idOf(3))
        savePainting(PaintingDomain(pattern, TwoSquares.getPieceMap(pattern), painted = listOf(0)))
        assertEquals("second", getGallery().first().current.picture.id)

        savePainting(PaintingDomain(second, TwoSquares.getPieceMap(second), listOf(0, 1, 2)))
        assertEquals("first", getGallery().first().current.picture.id)
    }
}
