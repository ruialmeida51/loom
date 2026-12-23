package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private val PictureHeight = 160.dp

/**
 * The way into a game from the Games page.
 *
 * @param picture fills the top of the card.
 */
@Composable
fun GameCard(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    picture: @Composable (modifier: Modifier) -> Unit,
) {
    LoomCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues()) {
        picture(Modifier.fillMaxWidth().height(PictureHeight))
        Column(Modifier.padding(LoomSpacing.content)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
