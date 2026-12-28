package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned

/** Null on pages where nothing flies about. */
internal val LocalStairsStage = compositionLocalOf<StairsStage?> { null }

/** Tells the [stage] where [place] is. */
internal fun Modifier.stagePlace(stage: StairsStage?, place: StagePlace): Modifier =
    if (stage == null) this else onGloballyPositioned { stage.put(place = place, at = it) }
