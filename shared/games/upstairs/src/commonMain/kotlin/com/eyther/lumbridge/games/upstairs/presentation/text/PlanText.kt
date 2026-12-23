package com.eyther.lumbridge.games.upstairs.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.upstairs.domain.model.FoeMoveDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.plan_hit
import com.eyther.lumbridge.games.upstairs.generated.resources.plan_hits
import com.eyther.lumbridge.games.upstairs.presentation.board.word
import org.jetbrains.compose.resources.stringResource

/** What a foe will do next, for a screen reader. */
@Composable
internal fun FoeMoveDomain.text(): String {
    val word = word
    return when {
        word != null -> stringResource(word.text)
        this is FoeMoveDomain.Hit && times > 1 ->
            stringResource(Res.string.plan_hits, damage, times)
        this is FoeMoveDomain.Hit -> stringResource(Res.string.plan_hit, damage)
        else -> ""
    }
}
