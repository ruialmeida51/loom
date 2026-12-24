package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity

private const val LARGE_TEXT = 1.3f

/** Whether words need so much room that something else has to make way. */
@Composable
internal fun isLargeText(): Boolean = LocalDensity.current.fontScale >= LARGE_TEXT
