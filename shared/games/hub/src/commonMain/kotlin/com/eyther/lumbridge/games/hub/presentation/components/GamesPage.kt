package com.eyther.lumbridge.games.hub.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.presentation.components.ButtonBoxCard
import com.eyther.lumbridge.games.catrunner.presentation.components.CatRunnerCard
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.duststorm.presentation.components.DustStormCard
import com.eyther.lumbridge.games.hub.generated.resources.Res
import com.eyther.lumbridge.games.hub.generated.resources.games
import com.eyther.lumbridge.games.hub.generated.resources.games_description
import com.eyther.lumbridge.games.hub.generated.resources.games_engine
import com.eyther.lumbridge.games.hub.presentation.navigation.GamesDestination
import com.eyther.lumbridge.games.nestguard.presentation.components.NestGuardCard
import com.eyther.lumbridge.games.quietcolours.presentation.components.QuietColoursCard
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.GalleryScreenViewModelContract
import com.eyther.lumbridge.games.shedwar.presentation.components.WarOfTheShedsCard
import com.eyther.lumbridge.games.sockmatch.presentation.components.SockMatchCard
import com.eyther.lumbridge.games.tidyup.presentation.components.TidyUpCard
import com.eyther.lumbridge.games.upstairs.presentation.components.UpTheStairsCard
import org.jetbrains.compose.resources.stringResource

/** Each game brings its own card and keeps it up to date, so the page itself has no state. */
@Composable
internal fun GamesPage(
    quietColoursViewModel: GalleryScreenViewModelContract,
    onBack: () -> Unit,
    onGame: (game: GamesDestination) -> Unit,
) {
    GameScaffold(title = stringResource(Res.string.games), onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).testTag("games_content"),
            contentPadding = PaddingValues(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            item(key = "description") {
                Text(
                    text = stringResource(Res.string.games_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item(key = "quiet_colours") {
                QuietColoursCard(
                    viewModel = quietColoursViewModel,
                    onClick = { onGame(GamesDestination.QuietColours) },
                )
            }
            item(key = "nest_guard") {
                NestGuardCard(onClick = { onGame(GamesDestination.NestGuard) })
            }
            item(key = "button_box") {
                ButtonBoxCard(onClick = { onGame(GamesDestination.ButtonBox) })
            }
            item(key = "dust_storm") {
                DustStormCard(onClick = { onGame(GamesDestination.DustStorm) })
            }
            item(key = "up_the_stairs") {
                UpTheStairsCard(onClick = { onGame(GamesDestination.UpTheStairs) })
            }
            item(key = "war_of_the_sheds") {
                WarOfTheShedsCard(onClick = { onGame(GamesDestination.WarOfTheSheds) })
            }
            item(key = "sock_match") {
                SockMatchCard(onClick = { onGame(GamesDestination.SockMatch) })
            }
            item(key = "tidy_up") {
                TidyUpCard(onClick = { onGame(GamesDestination.TidyUp) })
            }
            item(key = "cat_runner") {
                CatRunnerCard(onClick = { onGame(GamesDestination.CatRunner) })
            }
            item(key = "engine") {
                Text(
                    text = stringResource(Res.string.games_engine),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
