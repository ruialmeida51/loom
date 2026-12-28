package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit

/** The size of letters that are part of a picture, which stay as large as the picture. */
@Composable
internal fun Dp.asLetters(): TextUnit = with(LocalDensity.current) { toSp() }

@Composable
internal fun TextUnit.asPixels(): Float = with(LocalDensity.current) { toPx() }
