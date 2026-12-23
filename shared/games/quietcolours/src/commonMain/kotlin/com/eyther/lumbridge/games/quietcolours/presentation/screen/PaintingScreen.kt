package com.eyther.lumbridge.games.quietcolours.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.start_over_confirm
import com.eyther.lumbridge.games.quietcolours.generated.resources.start_over_keep
import com.eyther.lumbridge.games.quietcolours.generated.resources.start_over_message
import com.eyther.lumbridge.games.quietcolours.generated.resources.start_over_title
import com.eyther.lumbridge.games.quietcolours.presentation.board.BoardFrame
import com.eyther.lumbridge.games.quietcolours.presentation.board.PaintingBoardState
import com.eyther.lumbridge.games.quietcolours.presentation.board.rememberPaintingBoard
import com.eyther.lumbridge.games.quietcolours.presentation.components.ColourRow
import com.eyther.lumbridge.games.quietcolours.presentation.components.ColourRowHeight
import com.eyther.lumbridge.games.quietcolours.presentation.components.FinishedPanel
import com.eyther.lumbridge.games.quietcolours.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.quietcolours.presentation.components.OtherNumberNote
import com.eyther.lumbridge.games.quietcolours.presentation.components.PaintingBoard
import com.eyther.lumbridge.games.quietcolours.presentation.components.PaintingTools
import com.eyther.lumbridge.games.quietcolours.presentation.components.PaintingTopRow
import com.eyther.lumbridge.games.quietcolours.presentation.components.ShowControls
import com.eyther.lumbridge.games.quietcolours.presentation.components.WholePictureButton
import com.eyther.lumbridge.games.quietcolours.presentation.mapper.getString
import com.eyther.lumbridge.games.quietcolours.presentation.theme.DeskColor
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PaintingScreenViewModelContract
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PaintingState

private val TopRowHeight = FloatingControlSize + 16.dp
private val FinishedPanelHeight = 214.dp
private val BareEdge = 16.dp

@Composable
fun PaintingScreen(
    viewModel: PaintingScreenViewModelContract,
    onBack: () -> Unit,
    onPicture: (pictureId: String) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PaintingInnerScreen(
        state = state,
        onBack = onBack,
        onNumberSelected = viewModel::onNumberSelected,
        onPiecePainted = viewModel::onPiecePainted,
        onStartOver = viewModel::onStartOver,
        onNext = { viewModel.onNextPicture(onFound = onPicture) },
    )
    if (state.confirmingStartOver) {
        DestructiveConfirmation(
            confirmation = DestructiveConfirmationUi(
                title = TextResource.Resource(Res.string.start_over_title),
                message = TextResource.Resource(Res.string.start_over_message),
                confirmText = TextResource.Resource(Res.string.start_over_confirm),
                cancelText = TextResource.Resource(Res.string.start_over_keep),
            ),
            busy = false,
            confirmationTag = "confirm_start_over",
            onConfirm = viewModel::onStartOverConfirmed,
            onDismiss = viewModel::onStartOverCancelled,
        )
    }
}

@Composable
private fun PaintingInnerScreen(
    state: PaintingState,
    onBack: () -> Unit,
    onNumberSelected: (number: Int) -> Unit,
    onPiecePainted: (piece: Int) -> Unit,
    onStartOver: () -> Unit,
    onNext: () -> Unit,
) {
    val painting = state.painting
    val haptics = LocalHapticFeedback.current
    var controlsHidden by rememberSaveable { mutableStateOf(false) }
    var otherNumber by remember { mutableStateOf<Int?>(null) }
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(DeskColor).testTag("quiet_colours_painting"),
    ) {
        val board = painting?.let {
            rememberPaintingBoard(
                painting = it,
                round = state.round,
                onPiecePainted = onPiecePainted,
            )
        }
        if (painting == null || board == null) {
            PaintingTopRow(modifier = Modifier.padding(insets), onBack = onBack)
            return@BoxWithConstraints
        }
        val title = painting.picture.title.getString()
        BoardUpdates(
            board = board,
            number = state.number,
            width = maxWidth,
            height = maxHeight,
            top = insets.calculateTopPadding() + if (controlsHidden) BareEdge else TopRowHeight,
            bottom = insets.calculateBottomPadding() + when {
                state.finished -> FinishedPanelHeight
                controlsHidden -> BareEdge
                else -> ColourRowHeight
            },
        )
        PaintingBoard(
            modifier = Modifier.fillMaxSize(),
            board = board,
            title = title,
            numberCount = painting.picture.palette.size,
            chosen = state.number,
            onOtherNumber = { number -> otherNumber = number },
            onNumberHeld = { number ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                otherNumber = null
                onNumberSelected(number)
            },
        )
        PaintingTopRow(modifier = Modifier.padding(insets), onBack = onBack) {
            when {
                state.finished -> Unit
                controlsHidden -> {
                    Box(Modifier.weight(1f))
                    ShowControls(onShow = { controlsHidden = false })
                }
                else ->
                    PaintingTools(
                        title = title,
                        percent = painting.percent,
                        onFind = state.hiddenPiece?.let { piece -> { board.showPiece(piece) } },
                        onHide = { controlsHidden = true },
                    )
            }
        }
        OtherNumberNote(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = insets.calculateTopPadding() + TopRowHeight),
            number = otherNumber,
            onGone = { otherNumber = null },
        )
        if (state.finished) {
            FinishedPanel(
                modifier = Modifier.align(Alignment.BottomCenter),
                title = title,
                painting = painting,
                onStartOver = onStartOver,
                onWatch = { board.startReplay(order = painting.painted) },
                onNext = onNext,
            )
        } else {
            Box(Modifier.align(Alignment.BottomEnd).padding(insets)) {
                val edge = if (controlsHidden) BareEdge else ColourRowHeight
                if (board.view.zoom > PaintingBoardState.ZOOMED_IN) {
                    WholePictureButton(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 12.dp, bottom = edge),
                        onClick = board::showWhole,
                    )
                }
                if (!controlsHidden) {
                    ColourRow(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        painting = painting,
                        number = state.number,
                        onNumber = onNumberSelected,
                    )
                }
            }
        }
    }
}

/** Tells the board what only the screen knows: its size, what covers it and the colour in hand. */
@Composable
private fun BoardUpdates(
    board: PaintingBoardState,
    number: Int?,
    width: Dp,
    height: Dp,
    top: Dp,
    bottom: Dp,
) {
    val frame = with(LocalDensity.current) {
        BoardFrame(
            width = width.toPx(),
            height = height.toPx(),
            top = top.toPx(),
            bottom = bottom.toPx(),
            density = density,
        )
    }
    LaunchedEffect(board, number) { board.onChosenChanged(number) }
    LaunchedEffect(board, frame) { board.onFrameChanged(frame) }
}
