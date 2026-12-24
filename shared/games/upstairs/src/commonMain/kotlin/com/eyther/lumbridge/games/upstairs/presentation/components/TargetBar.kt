package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.score_of
import com.eyther.lumbridge.games.upstairs.generated.resources.score_spoken
import com.eyther.lumbridge.games.upstairs.presentation.board.Lifted
import com.eyther.lumbridge.games.upstairs.presentation.board.Track
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import org.jetbrains.compose.resources.stringResource

/** The score against what the stair asks for. */
@Composable
internal fun TargetBar(score: WholeNumber, target: WholeNumber, modifier: Modifier = Modifier) {
    val part by animateFloatAsState(score.partOf(target).coerceIn(0f, 1f))
    val spoken = stringResource(Res.string.score_spoken, bigNumber(score), bigNumber(target))
    Box(
        modifier = modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .heightIn(min = 24.dp)
            .clip(CircleShape)
            .drawBehind {
                drawRect(Track)
                drawRoundRect(
                    color = Lifted,
                    size = size.copy(width = size.width * part),
                    cornerRadius = CornerRadius(size.height / 2),
                )
            }
            .clearAndSetSemantics { contentDescription = spoken }
            .testTag("stairs_target"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.score_of, bigNumber(score), bigNumber(target)),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
        )
    }
}
