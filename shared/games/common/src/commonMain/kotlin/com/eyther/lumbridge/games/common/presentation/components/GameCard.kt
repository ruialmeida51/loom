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
import com.eyther.lumbridge.games.common.generated.resources.Res
import com.eyther.lumbridge.games.common.generated.resources.for_older
import org.jetbrains.compose.resources.stringResource

private val PictureHeight = 160.dp

/**
 * The way into a game from the Games page.
 *
 * @param forOlder says so on the card, for a game that is hard or a little scary.
 * @param picture fills the top of the card.
 */
@Composable
fun GameCard(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    forOlder: Boolean = false,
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
            if (forOlder) {
                Text(
                    modifier = Modifier.padding(top = LoomSpacing.extraSmall),
                    text = stringResource(Res.string.for_older),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
