package com.eyther.lumbridge.games.sockmatch.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.games.common.presentation.components.GameFact
import com.eyther.lumbridge.games.common.presentation.components.GameResults
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.done_1
import com.eyther.lumbridge.games.sockmatch.generated.resources.done_2
import com.eyther.lumbridge.games.sockmatch.generated.resources.done_3
import com.eyther.lumbridge.games.sockmatch.generated.resources.done_4
import com.eyther.lumbridge.games.sockmatch.generated.resources.done_5
import com.eyther.lumbridge.games.sockmatch.generated.resources.done_chair
import com.eyther.lumbridge.games.sockmatch.generated.resources.done_no_chair
import com.eyther.lumbridge.games.sockmatch.generated.resources.done_short
import com.eyther.lumbridge.games.sockmatch.generated.resources.enough
import com.eyther.lumbridge.games.sockmatch.generated.resources.fact_buttons
import com.eyther.lumbridge.games.sockmatch.generated.resources.fact_folds
import com.eyther.lumbridge.games.sockmatch.generated.resources.fact_multiplier
import com.eyther.lumbridge.games.sockmatch.generated.resources.fact_points
import com.eyther.lumbridge.games.sockmatch.generated.resources.multiplier
import com.eyther.lumbridge.games.sockmatch.generated.resources.plus
import com.eyther.lumbridge.games.sockmatch.generated.resources.wash
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val SETTLE_MILLIS = 1_100L
private val Titles = listOf(
    Res.string.done_1,
    Res.string.done_2,
    Res.string.done_3,
    Res.string.done_4,
    Res.string.done_5,
)

/** Shown once the last socks have flown off. */
@Composable
internal fun WashResults(wash: WashDomain, onNext: () -> Unit, onLeave: () -> Unit) {
    var settled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SETTLE_MILLIS)
        settled = true
    }
    if (!settled) return
    GameResults(
        modifier = Modifier.testTag("sock_results"),
        title = stringResource(Titles[wash.number % Titles.size]),
        text = when {
            wash.limited -> stringResource(Res.string.done_short)
            wash.fullLines == 0 -> stringResource(Res.string.done_no_chair)
            else -> pluralStringResource(Res.plurals.done_chair, wash.fullLines, wash.fullLines)
        },
        facts = listOf(
            GameFact(
                value = gameNumber(wash.points.toDouble()),
                label = stringResource(Res.string.fact_points),
            ),
            GameFact(
                value = wash.folds.toString(),
                label = stringResource(Res.string.fact_folds),
            ),
            GameFact(
                value = stringResource(Res.string.multiplier, wash.multiplier),
                label = stringResource(Res.string.fact_multiplier),
            ),
            GameFact(
                value = stringResource(Res.string.plus, wash.buttons),
                label = stringResource(Res.string.fact_buttons),
            ),
        ),
    ) {
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("sock_next"),
            text = stringResource(Res.string.wash, wash.number + 1),
            onClick = onNext,
        )
        LoomTonalButton(text = stringResource(Res.string.enough), onClick = onLeave)
    }
}
