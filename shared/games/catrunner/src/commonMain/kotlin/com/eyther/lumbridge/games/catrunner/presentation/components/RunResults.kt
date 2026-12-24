package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.games.catrunner.domain.model.RunCountsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunOutcomeDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.again
import com.eyther.lumbridge.games.catrunner.generated.resources.close_shaves
import com.eyther.lumbridge.games.catrunner.generated.resources.escapes
import com.eyther.lumbridge.games.catrunner.generated.resources.evidence
import com.eyther.lumbridge.games.catrunner.generated.resources.evidence_none
import com.eyther.lumbridge.games.catrunner.generated.resources.fish
import com.eyther.lumbridge.games.catrunner.generated.resources.go_home
import com.eyther.lumbridge.games.catrunner.generated.resources.metres
import com.eyther.lumbridge.games.catrunner.generated.resources.mission_done
import com.eyther.lumbridge.games.catrunner.generated.resources.mission_open
import com.eyther.lumbridge.games.catrunner.generated.resources.points
import com.eyther.lumbridge.games.catrunner.generated.resources.shop
import com.eyther.lumbridge.games.catrunner.generated.resources.shop_affordable
import com.eyther.lumbridge.games.catrunner.generated.resources.verdict_1
import com.eyther.lumbridge.games.catrunner.generated.resources.verdict_2
import com.eyther.lumbridge.games.catrunner.generated.resources.verdict_3
import com.eyther.lumbridge.games.catrunner.generated.resources.verdict_4
import com.eyther.lumbridge.games.catrunner.generated.resources.verdict_record
import com.eyther.lumbridge.games.catrunner.presentation.text.countText
import com.eyther.lumbridge.games.catrunner.presentation.text.text
import com.eyther.lumbridge.games.common.presentation.components.GameFact
import com.eyther.lumbridge.games.common.presentation.components.GameResults
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val EVIDENCE = 3

/** What the cat is accused of this time. */
@Composable
internal fun RunResults(
    outcome: RunOutcomeDomain,
    canBuy: Boolean,
    onLeave: () -> Unit,
    onAgain: () -> Unit,
    onShop: () -> Unit,
) {
    val counts = outcome.counts
    GameResults(
        modifier = Modifier.testTag("cat_results"),
        title = verdict(outcome),
        text = evidence(counts),
        facts = listOf(
            GameFact(
                value = gameNumber(counts.metres.toDouble()),
                label = stringResource(Res.string.metres),
            ),
            GameFact(
                value = gameNumber(outcome.points.toDouble()),
                label = stringResource(Res.string.points),
            ),
            GameFact(
                value = "+${counts.fish + outcome.extraFish}",
                label = stringResource(Res.string.fish),
            ),
            if (counts.escapes > 0) {
                GameFact(
                    value = counts.escapes.toString(),
                    label = stringResource(Res.string.escapes),
                )
            } else {
                GameFact(
                    value = counts.closeShaves.toString(),
                    label = stringResource(Res.string.close_shaves),
                )
            },
        ),
    ) {
        LoomButton(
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
        for ((mission, isDone) in outcome.done) {
            GameRow(
                title = mission.text(),
                text = if (isDone) {
                    stringResource(Res.string.mission_done, mission.pay)
                } else {
                    stringResource(Res.string.mission_open)
                },
                marked = isDone,
            )
        }
        LoomTonalButton(
            modifier = Modifier.fillMaxWidth().testTag("cat_home"),
            text = stringResource(Res.string.go_home),
            onClick = onLeave,
        )
    }
}

@Composable
private fun verdict(outcome: RunOutcomeDomain): String {
    if (outcome.record) return stringResource(Res.string.verdict_record)
    val verdicts = listOf(
        Res.string.verdict_1,
        Res.string.verdict_2,
        Res.string.verdict_3,
        Res.string.verdict_4,
    )
    return stringResource(verdicts[outcome.progress.runs % verdicts.size])
}

@Composable
private fun evidence(counts: RunCountsDomain): String {
    val most = counts.loot.entries.sortedByDescending { it.value }.take(EVIDENCE)
    if (most.isEmpty()) return stringResource(Res.string.evidence_none)
    val list = most.map { (loot, count) -> pluralStringResource(loot.countText, count, count) }
    return stringResource(Res.string.evidence, list.joinToString())
}
