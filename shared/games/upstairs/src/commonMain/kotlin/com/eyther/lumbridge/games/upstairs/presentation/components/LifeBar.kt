package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.score_spoken
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.Lifted
import com.eyther.lumbridge.games.upstairs.presentation.board.Track
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingBeat
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import org.jetbrains.compose.resources.stringResource

/**
 * What is left of whoever guards the stair. What a hand would take is gold while it is counted, and
 * what it took stays white for a moment.
 */
@Composable
internal fun LifeBar(climb: ClimbDomain, counting: CountingGlance?, modifier: Modifier = Modifier) {
    val target = climb.here.target
    val isHit = counting?.beat == CountingBeat.HIT
    val score = if (counting != null && isHit) climb.score + counting.counted.score else climb.score
    val left = 1 - score.partOf(target).coerceIn(0f, 1f)
    val after = if (counting == null) left else 1 - counting.partOf(climb).coerceIn(0f, 1f)
    val shown by animateFloatAsState(targetValue = left, animationSpec = tween(140))
    val lag by animateFloatAsState(
        targetValue = left,
        animationSpec = tween(durationMillis = 500, delayMillis = 250),
    )
    val spoken = stringResource(Res.string.score_spoken, bigNumber(score), bigNumber(target))
    Box(
        modifier = modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .heightIn(min = 28.dp)
            .clip(RoundedCornerShape(10.dp))
            .drawBehind {
                drawRect(Track)
                drawRect(color = Color.White, size = size.copy(width = size.width * lag))
                drawRect(color = Lifted, size = size.copy(width = size.width * shown))
                drawRect(
                    color = Gold,
                    topLeft = Offset(x = size.width * after.coerceAtMost(shown), y = 0f),
                    size = size.copy(width = size.width * (shown - after).coerceAtLeast(0f)),
                )
                drawRect(
                    color = Color.White,
                    size = size.copy(width = size.width * shown, height = size.height / 4),
                    alpha = 0.22f,
                )
            }
            .clearAndSetSemantics { contentDescription = spoken }
            .testTag("stairs_target"),
        contentAlignment = Alignment.Center,
    ) {
        OutlinedText(
            text = bigNumber(target - score),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            colour = Color.White,
        )
    }
}
