package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.see_hands
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import org.jetbrains.compose.resources.stringResource

/** Names what is below it. @param end something to tap at the end of the row. */
@Composable
internal fun HouseHeading(text: String, end: (@Composable () -> Unit)? = null) = Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(
        modifier = Modifier.weight(1f).semantics { heading() },
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    end?.invoke()
}

/** A line to read, for something that is worth knowing right now. */
@Composable
internal fun HouseNote(text: String) = Text(
    modifier = Modifier.fillMaxWidth(),
    text = text,
    style = MaterialTheme.typography.labelLarge,
    color = Gold,
)

/** Opens what the hands are worth, the deck and the house. */
@Composable
internal fun HandsButton(onClick: () -> Unit) = FloatingControl(
    modifier = Modifier.testTag("stairs_hands"),
    label = stringResource(Res.string.see_hands),
    onClick = onClick,
) {
    LoomIcon(modifier = Modifier.size(20.dp), glyph = Glyph.DOCUMENT, decorative = true)
}
