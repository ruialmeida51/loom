package com.eyther.lumbridge.games.quietcolours.presentation.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.presentation.drawing.PictureSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The board of [painting], or null while its outlines are read. From then on the board knows by
 * itself what is coloured, so a new [round] needs a new board.
 */
@Composable
internal fun rememberPaintingBoard(
    painting: PaintingDomain,
    round: Int,
    onPiecePainted: (piece: Int) -> Unit,
): PaintingBoardState? {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    val latestPainting by rememberUpdatedState(painting)
    val piecePainted by rememberUpdatedState(onPiecePainted)
    var board by remember(painting.picture.id, round, density) {
        mutableStateOf<PaintingBoardState?>(null)
    }
    LaunchedEffect(painting.picture.id, round, density) {
        val sheet = withContext(Dispatchers.Default) { PictureSheet(latestPainting) }
        board = PaintingBoardState(
            sheet = sheet,
            painted = latestPainting.painted,
            density = density,
            scope = scope,
            onPaint = { piece -> piecePainted(piece) },
        )
    }

    return board
}
