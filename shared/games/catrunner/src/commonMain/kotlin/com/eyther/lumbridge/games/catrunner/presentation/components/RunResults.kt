package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.games.catrunner.domain.model.EscapeOutcomeDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.again
import com.eyther.lumbridge.games.catrunner.generated.resources.fish
import com.eyther.lumbridge.games.catrunner.generated.resources.go_home
import com.eyther.lumbridge.games.catrunner.generated.resources.golden
import com.eyther.lumbridge.games.catrunner.generated.resources.next_level
import com.eyther.lumbridge.games.catrunner.generated.resources.shop
import com.eyther.lumbridge.games.catrunner.generated.resources.shop_affordable
import com.eyther.lumbridge.games.catrunner.generated.resources.verdict_clean
import com.eyther.lumbridge.games.catrunner.generated.resources.verdict_everything
import com.eyther.lumbridge.games.catrunner.generated.resources.verdict_home
import com.eyther.lumbridge.games.catrunner.generated.resources.verdict_record
import com.eyther.lumbridge.games.catrunner.presentation.text.nameText
import com.eyther.lumbridge.games.common.presentation.components.GameFact
import com.eyther.lumbridge.games.common.presentation.components.GameResults
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import org.jetbrains.compose.resources.stringResource

/** What the cat got away with this time. */
@Composable
internal fun RunResults(
    outcome: EscapeOutcomeDomain,
    canBuy: Boolean,
    onLeave: () -> Unit,
    onNext: () -> Unit,
    onAgain: () -> Unit,
    onShop: () -> Unit,
) = GameResults(
    modifier = Modifier.testTag("cat_results"),
    title = stringResource(
        when {
            outcome.secrets == outcome.secretsOf -> Res.string.verdict_everything
            outcome.clean -> Res.string.verdict_clean
            outcome.isBest -> Res.string.verdict_record
            else -> Res.string.verdict_home
        },
    ),
    text = stringResource(outcome.loot.nameText),
    facts = listOf(
        GameFact(
            value = "+${gameNumber(outcome.paid.toDouble())}",
            label = stringResource(Res.string.fish),
        ),
        GameFact(
            value = "${outcome.secrets}/${outcome.secretsOf}",
            label = stringResource(Res.string.golden),
        ),
    ),
) {
    LoomButton(
        modifier = Modifier.fillMaxWidth().testTag("cat_next"),
        text = stringResource(Res.string.next_level, outcome.level + 1),
        onClick = onNext,
    )
    LoomTonalButton(
        modifier = Modifier.fillMaxWidth().testTag("cat_again"),
        text = stringResource(Res.string.again),
        onClick = onAgain,
    )
    if (canBuy) {
        GameRow(
            modifier = Modifier.testTag("cat_results_shop"),
            title = stringResource(Res.string.shop),
            text = stringResource(Res.string.shop_affordable),
            marked = true,
            onClick = onShop,
        )
    }
    LoomTonalButton(
        modifier = Modifier.fillMaxWidth().testTag("cat_home"),
        text = stringResource(Res.string.go_home),
        onClick = onLeave,
    )
}
