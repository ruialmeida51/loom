package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val LoadingCardInset = 14.dp // Where the rows of a card start.

/** Stands in for a card of joined rows on a first load. */
@Composable
fun LoadingCard(modifier: Modifier = Modifier) {
    GroupedSurface(modifier = modifier) {
        LoadingRows(modifier = Modifier.padding(horizontal = LoadingCardInset))
    }
}
