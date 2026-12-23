package com.eyther.lumbridge.games.quietcolours.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.other_number
import com.eyther.lumbridge.games.quietcolours.generated.resources.whole_picture
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val NOTE_MILLIS = 1800L

/** Says which colour the piece just touched wants, and leaves by itself. */
@Composable
internal fun OtherNumberNote(number: Int?, onGone: () -> Unit, modifier: Modifier = Modifier) {
    if (number == null) return
    LaunchedEffect(number) {
        delay(NOTE_MILLIS)
        onGone()
    }
    Surface(
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.inverseSurface,
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            text = stringResource(Res.string.other_number, number),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
internal fun WholePictureButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(FloatingControlSize),
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 3.dp,
    ) {
        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.whole_picture),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
