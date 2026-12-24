package com.eyther.lumbridge.games.upstairs.presentation.text

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.number.wholeNumber
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.buttons
import com.eyther.lumbridge.games.upstairs.generated.resources.gain_multiplier
import com.eyther.lumbridge.games.upstairs.generated.resources.gain_points
import com.eyther.lumbridge.games.upstairs.generated.resources.gain_times
import com.eyther.lumbridge.games.upstairs.generated.resources.nothing_yet
import com.eyther.lumbridge.games.upstairs.generated.resources.plus
import com.eyther.lumbridge.games.upstairs.generated.resources.times
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.PointsBright
import com.eyther.lumbridge.games.upstairs.presentation.board.TimesBright
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** The part of a gain that matters most, as short as it goes: +7 or ×2. */
@Composable
internal fun shortGain(gain: GainDomain): String = when {
    gain.times != WHOLE -> stringResource(Res.string.times, hundredths(wholeNumber(gain.times)))
    gain.multiplier != 0 -> stringResource(Res.string.plus, gain.multiplier.toString())
    gain.points != 0 -> stringResource(Res.string.plus, gain.points.toString())
    else -> stringResource(Res.string.plus, gain.buttons.toString())
}

/** The same with its unit, for a sentence. */
@Composable
internal fun wholeGain(gain: GainDomain): String = when {
    gain.times != WHOLE ->
        stringResource(Res.string.gain_times, hundredths(wholeNumber(gain.times)))
    gain.multiplier != 0 ->
        stringResource(Res.string.gain_multiplier, gain.multiplier.toString())
    gain.points != 0 -> stringResource(Res.string.gain_points, gain.points.toString())
    gain.buttons != 0 ->
        pluralStringResource(Res.plurals.buttons, gain.buttons, gain.buttons)
    else -> stringResource(Res.string.nothing_yet)
}

// Blue for points, red for the multiplier and gold for buttons, always beside the words.
internal val GainDomain.colour: Color
    get() = when {
        times != WHOLE || multiplier != 0 -> TimesBright
        points != 0 -> PointsBright
        else -> Gold
    }
