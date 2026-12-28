package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.hear
import com.eyther.lumbridge.games.upstairs.presentation.board.hearTotal
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingBeat
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance

/** The noises of a climb. Each step of a hand is higher than the one before. */
@Composable
internal fun ClimbSounds(climb: ClimbDomain, picked: Int, counting: CountingGlance?) {
    val sounds = LocalGameSounds.current
    LaunchedEffect(climb.page::class, climb.stair) { sounds.hear(climb.page) }
    LaunchedEffect(picked) {
        if (picked > 0) sounds.play(sound = GameSoundDomain.PICK_UP, step = picked - 1)
    }
    LaunchedEffect(climb.buttons, climb.charms.size, climb.treats.size) {
        if (climb.page is StairsPageDomain.Shop) sounds.play(GameSoundDomain.PUT_DOWN)
    }
    LaunchedEffect(counting) {
        when (counting?.beat) {
            null, CountingBeat.HELD -> Unit
            CountingBeat.LANDING -> if (counting.landed > 0) sounds.play(GameSoundDomain.PUT_DOWN)
            CountingBeat.COUNTING -> counting.step?.let { step ->
                sounds.hear(
                    step = step,
                    part = counting.shown.toFloat() / counting.counted.steps.size,
                )
            }
            CountingBeat.TOTALLED -> sounds.hearTotal(
                counting = counting,
                share = counting.shareOfRest(climb),
            )
            CountingBeat.FLYING -> sounds.play(GameSoundDomain.SWISH)
            CountingBeat.HIT -> sounds.play(GameSoundDomain.CRASH)
        }
    }
}
