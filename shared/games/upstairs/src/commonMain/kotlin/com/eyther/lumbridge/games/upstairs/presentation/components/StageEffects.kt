package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountSourceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountStepDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.StagePlace
import com.eyther.lumbridge.games.upstairs.presentation.board.StairsStage
import com.eyther.lumbridge.games.upstairs.presentation.board.TimesBright
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import com.eyther.lumbridge.games.upstairs.presentation.text.colour
import com.eyther.lumbridge.games.upstairs.presentation.text.shortGain
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingBeat
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.FLYING_SECONDS
import kotlinx.coroutines.delay

// Whoever is beaten takes the blow first.
internal const val SHATTERS_AFTER = 450L
private const val SMOULDERS = 0.5f
private const val BURNS = 0.75f

/** Turns the moments of a hand into what is seen on the [stage]. */
@Composable
internal fun StageEffects(stage: StairsStage, climb: ClimbDomain, counting: CountingGlance?) {
    val gain = counting?.step?.gain?.let { shortGain(it) }
    val score = counting?.let { bigNumber(it.counted.score) }.orEmpty()
    val currentClimb by rememberUpdatedState(climb)
    LaunchedEffect(counting) {
        when (counting?.beat) {
            null -> stage.warm(to = 0f)
            CountingBeat.COUNTING -> stage.count(
                step = counting.step ?: return@LaunchedEffect,
                shown = counting.shown,
                gain = gain.orEmpty(),
                share = counting.shareOfRest(currentClimb),
            )
            CountingBeat.LANDING, CountingBeat.HELD -> Unit
            CountingBeat.TOTALLED -> stage.total(isBeaten = counting.isBeaten)
            CountingBeat.FLYING -> stage.throwScore(
                text = score,
                from = stage.areaOf(StagePlace.Values)?.center ?: return@LaunchedEffect,
                to = stage.areaOf(StagePlace.Guard)?.center ?: return@LaunchedEffect,
                seconds = FLYING_SECONDS * counting.pace,
            )
            CountingBeat.HIT -> stage.hit(
                name = currentClimb.here.picture,
                score = score,
                share = counting.shareOfRest(currentClimb),
                isBeaten = counting.isBeaten,
            )
        }
    }
}

private fun StairsStage.count(
    step: CountStepDomain,
    shown: Int,
    gain: String,
    share: Float,
) {
    warm(to = heatOf(share))
    val isTimes = step.gain.times > WHOLE
    val at = placeOf(step.source) ?: return
    if (step.source is CountSourceDomain.Hand) {
        shake(strength = 5f)
        return
    }
    say(text = gain, at = at, colour = step.gain.colour, size = if (isTimes) 38f else 26f)
    sparks(at = at, count = 3 + shown.coerceAtMost(6), colour = step.gain.colour)
    shake(strength = if (isTimes) 10f else 1.2f + shown * 0.2f)
    if (isTimes) ring(at = at, colour = TimesBright)
}

private fun StairsStage.total(isBeaten: Boolean) {
    val at = areaOf(StagePlace.Values)?.center ?: return
    shake(strength = if (isBeaten) 14f else 7f)
    flash(strength = if (isBeaten) 0.26f else 0.1f)
    ring(at = at, colour = if (isBeaten) Gold else Color.White)
    sparks(at = at, count = if (isBeaten) 26 else 10)
}

private suspend fun StairsStage.hit(
    name: String,
    score: String,
    share: Float,
    isBeaten: Boolean,
) {
    val area = areaOf(StagePlace.Guard) ?: return
    val strength = share.coerceIn(0.1f, 1f)
    warm(to = 0f)
    shake(strength = 8 + 12 * strength)
    flash(strength = 0.1f + 0.12f * strength)
    shatter(name = name, area = area, share = 0.02f + 0.05f * strength, piece = 2)
    say(text = score, at = area.center, colour = Color.White, size = 34 + 14 * strength)
    if (!isBeaten) return
    delay(SHATTERS_AFTER)
    shatter(name = name, area = area, share = 0.9f, piece = 4)
    shake(strength = 22f)
    flash(strength = 0.38f)
    ring(at = area.center, colour = Color.White)
    sparks(at = area.center, count = 40)
}

// It smoulders on the way to the target, and burns from there on.
private fun heatOf(share: Float): Float =
    if (share < 1) share * SMOULDERS else BURNS + (share - 1).coerceAtMost(1f) * (1 - BURNS)

// Over a card, under a charm, and on whatever else it was.
private fun StairsStage.placeOf(source: CountSourceDomain): Offset? = when (source) {
    is CountSourceDomain.Card -> areaOf(StagePlace.Card(source.id))?.topCenter
    is CountSourceDomain.Charm ->
        areaOf(StagePlace.Charm(source.charm))?.let { it.bottomCenter + under(it) }
    is CountSourceDomain.Rule -> areaOf(StagePlace.Guard)?.center
    is CountSourceDomain.Hand, is CountSourceDomain.Fairness -> areaOf(StagePlace.Values)?.center
}

private fun under(charm: Rect) = Offset(x = 0f, y = charm.height / 6)
