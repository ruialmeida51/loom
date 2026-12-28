package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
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
import kotlinx.coroutines.delay

private const val SHATTERS_AFTER = 450L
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
            CountingBeat.LANDING -> stage.land(counting)
            CountingBeat.COUNTING -> stage.count(
                step = counting.step ?: return@LaunchedEffect,
                shown = counting.shown,
                gain = gain.orEmpty(),
                part = counting.partOf(currentClimb),
            )
            CountingBeat.HELD -> Unit
            CountingBeat.TOTALLED -> stage.total(part = counting.partOf(currentClimb))
            CountingBeat.FLYING -> stage.throwScore(
                text = score,
                from = stage.areaOf(StagePlace.Values)?.center ?: return@LaunchedEffect,
                to = stage.areaOf(StagePlace.Guard)?.center ?: return@LaunchedEffect,
            )
            CountingBeat.HIT -> stage.hit(
                name = currentClimb.here.picture,
                score = score,
                part = counting.partOf(currentClimb),
            )
        }
    }
}

/** How much of the whole stair is done if the hand ended now. It is beaten from 1 on. */
internal fun CountingGlance.partOf(climb: ClimbDomain): Float {
    val hand = if (isTotalled) counted.score else step.worth()
    return (climb.score + hand).partOf(climb.here.target)
}

private fun StairsStage.land(counting: CountingGlance) {
    val card = counting.counted.cards.getOrNull(counting.landed - 1) ?: return
    val area = areaOf(StagePlace.Card(card.id)) ?: return
    dust(at = area.bottomCenter, count = 5)
    shake(strength = 3f)
}

private fun StairsStage.count(step: CountStepDomain, shown: Int, gain: String, part: Float) {
    warm(to = if (part >= 1) BURNS + (part - 1).coerceAtMost(1f) / 4 else part * SMOULDERS)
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

private fun StairsStage.total(part: Float) {
    val at = areaOf(StagePlace.Values)?.center ?: return
    val wins = part >= 1
    shake(strength = if (wins) 14f else 7f)
    flash(strength = if (wins) 0.26f else 0.1f)
    ring(at = at, colour = if (wins) Gold else Color.White)
    sparks(at = at, count = if (wins) 26 else 10)
}

private suspend fun StairsStage.hit(name: String, score: String, part: Float) {
    val area = areaOf(StagePlace.Guard) ?: return
    val strength = part.coerceIn(0.1f, 1f)
    warm(to = 0f)
    shake(strength = 8 + 12 * strength)
    flash(strength = 0.1f + 0.12f * strength)
    shatter(name = name, area = area, share = 0.02f + 0.05f * strength, piece = 2)
    say(text = score, at = area.center, colour = Color.White, size = 34 + 14 * strength)
    if (part < 1) return
    delay(SHATTERS_AFTER)
    shatter(name = name, area = area, share = 0.9f, piece = 4)
    shake(strength = 22f)
    flash(strength = 0.38f)
    ring(at = area.center, colour = Color.White)
    sparks(at = area.center, count = 40)
}

// Over a card, under a charm, and on whatever else it was.
private fun StairsStage.placeOf(source: CountSourceDomain): Offset? = when (source) {
    is CountSourceDomain.Card -> areaOf(StagePlace.Card(source.id))?.topCenter
    is CountSourceDomain.Charm ->
        areaOf(StagePlace.Charm(source.charm))?.let { it.bottomCenter + under(it) }
    is CountSourceDomain.Rule -> areaOf(StagePlace.Guard)?.center
    is CountSourceDomain.Hand, is CountSourceDomain.Fairness -> areaOf(StagePlace.Values)?.center
}

private fun under(charm: Rect) = Offset(x = 0f, y = charm.height / 6)
