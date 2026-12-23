package com.eyther.lumbridge.games.hub.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.hub.generated.resources.Res
import com.eyther.lumbridge.games.hub.generated.resources.best_metres
import com.eyther.lumbridge.games.hub.generated.resources.best_neighbours
import com.eyther.lumbridge.games.hub.generated.resources.best_pictures
import com.eyther.lumbridge.games.hub.generated.resources.best_points
import com.eyther.lumbridge.games.hub.generated.resources.best_sets
import com.eyther.lumbridge.games.hub.generated.resources.best_stairs
import com.eyther.lumbridge.games.hub.generated.resources.best_things
import com.eyther.lumbridge.games.hub.generated.resources.best_time
import com.eyther.lumbridge.games.hub.generated.resources.best_waves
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
        GameDomain.NEST_GUARD -> Res.plurals.best_waves
        GameDomain.BUTTON_BOX -> Res.plurals.best_points
        GameDomain.UP_THE_STAIRS -> Res.plurals.best_stairs
        GameDomain.WAR_OF_THE_SHEDS -> Res.plurals.best_neighbours
        GameDomain.SOCK_MATCH -> Res.plurals.best_sets
        GameDomain.TIDY_UP -> Res.plurals.best_things
        GameDomain.CAT_RUNNER -> Res.plurals.best_metres
    }
    return pluralStringResource(words, best, gameNumber(best.toDouble()))
}
