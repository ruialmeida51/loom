package com.eyther.lumbridge.games.hub.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.hub.generated.resources.Res
import com.eyther.lumbridge.games.hub.generated.resources.best_metres
import com.eyther.lumbridge.games.hub.generated.resources.best_pictures
import com.eyther.lumbridge.games.hub.generated.resources.best_points
import com.eyther.lumbridge.games.hub.generated.resources.best_sets
import com.eyther.lumbridge.games.hub.generated.resources.best_stairs
import com.eyther.lumbridge.games.hub.generated.resources.best_time
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val MINUTE = 60

/** A best in the words of its game, such as 1204 points or 6:32. */
@Composable
internal fun bestText(game: GameDomain, best: Int): String {
    val words = when (game) {
        GameDomain.DUST_STORM -> return stringResource(
            Res.string.best_time,
            best / MINUTE,
            (best % MINUTE).toString().padStart(length = 2, padChar = '0'),
        )
        GameDomain.QUIET_COLOURS -> Res.plurals.best_pictures
        GameDomain.BUTTON_BOX -> Res.plurals.best_points
        GameDomain.UP_THE_STAIRS -> Res.plurals.best_stairs
        GameDomain.SOCK_MATCH -> Res.plurals.best_sets
        GameDomain.CAT_RUNNER -> Res.plurals.best_metres
    }
    return pluralStringResource(words, best, gameNumber(best.toDouble()))
}
