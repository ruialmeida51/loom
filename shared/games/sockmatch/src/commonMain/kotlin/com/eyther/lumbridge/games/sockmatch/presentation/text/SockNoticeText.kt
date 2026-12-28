package com.eyther.lumbridge.games.sockmatch.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.sockmatch.domain.model.SockHelperDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_cat_1
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_cat_2
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_cat_3
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_cat_left
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_chair_1
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_chair_2
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_chair_3
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_first
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_helper_any
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_helper_ball
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_helper_tumble
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_load_1
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_load_2
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_load_3
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_named
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_rare
import com.eyther.lumbridge.games.sockmatch.generated.resources.note_nothing_started
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockNotice
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val Loads = listOf(
    Res.string.note_load_1,
    Res.string.note_load_2,
    Res.string.note_load_3,
)
private val Chairs = listOf(
    Res.string.note_chair_1,
    Res.string.note_chair_2,
    Res.string.note_chair_3,
)
private val CatAnswers = listOf(Res.string.note_cat_1, Res.string.note_cat_2)

@Composable
internal fun SockNotice.text(): String = when (this) {
    is SockNotice.HowTo -> stringResource(Res.string.note_first)
    is SockNotice.MoreWashing -> stringResource(Loads[turn % Loads.size])
    is SockNotice.ToTheChair -> stringResource(Chairs[turn % Chairs.size])
    is SockNotice.Named -> stringResource(Res.string.note_named, stringResource(kind.nameText))
    is SockNotice.RareFound ->
        stringResource(Res.string.note_rare, stringResource(rare.nameText))
    is SockNotice.NewTrick -> stringResource(trick.introText)
    is SockNotice.HelperFound -> stringResource(
        when (helper) {
            SockHelperDomain.ANY_SOCK -> Res.string.note_helper_any
            SockHelperDomain.TUMBLE -> Res.string.note_helper_tumble
            SockHelperDomain.DRUM_BALL -> Res.string.note_helper_ball
        },
    )
    is SockNotice.NothingStarted -> stringResource(Res.string.note_nothing_started)
    is SockNotice.CatLeft -> stringResource(Res.string.note_cat_left)
    is SockNotice.CatPoked -> {
        val answer = CatAnswers.getOrNull(turn % (CatAnswers.size + 1))
        if (answer != null) {
            stringResource(answer)
        } else {
            pluralStringResource(Res.plurals.note_cat_3, foldsLeft, foldsLeft)
        }
    }
}
