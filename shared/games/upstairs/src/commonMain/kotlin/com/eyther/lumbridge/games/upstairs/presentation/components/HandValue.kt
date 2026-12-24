package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.upstairs.domain.model.HandGlanceDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.face_down
import com.eyther.lumbridge.games.upstairs.generated.resources.pick_cards
import com.eyther.lumbridge.games.upstairs.generated.resources.refused
import com.eyther.lumbridge.games.upstairs.generated.resources.values_spoken
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/**
 * What the picked cards would make, while they are being picked.
 *
 * @param hint what to do next, as long as somebody has never done it.
 */
@Composable
internal fun HandValue(glance: HandGlanceDomain?, hint: String?, modifier: Modifier = Modifier) {
    val zero = stringResource(Res.string.pick_cards)
    val kind = glance?.kind?.let { stringResource(it.nameText) }
    val title = when {
        glance == null -> hint ?: zero
        kind == null -> stringResource(Res.string.face_down)
        else -> kind
    }
    val points = glance?.let { bigNumber(it.points) } ?: "0"
    val multiplier = glance?.let { bigNumber(it.multiplier) } ?: "0"
    val refused = glance?.refused != null
    val spoken = when {
        kind == null -> title
        refused -> stringResource(Res.string.refused, kind)
        else -> stringResource(Res.string.values_spoken, kind, points, multiplier)
    }
    Column(
        modifier = modifier
            .testTag("stairs_value")
            .clearAndSetSemantics {
                contentDescription = spoken
                liveRegion = LiveRegionMode.Polite
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = if (refused) spoken else title,
            style = if (glance == null || refused) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.headlineSmall
            },
            color = if (glance == null && hint != null) Gold else Color.White,
            textAlign = TextAlign.Center,
        )
        ValueBoxes(
            modifier = Modifier.alpha(if (glance == null) 0.35f else 1f),
            points = if (kind == null && glance != null) "?" else points,
            multiplier = if (kind == null && glance != null) "?" else multiplier,
        )
        if (glance != null && hint != null) {
            Text(text = hint, style = MaterialTheme.typography.labelLarge, color = Gold)
        }
    }
}
