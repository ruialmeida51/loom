package com.eyther.lumbridge.games.hub.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.presentation.components.ButtonBoxCard
import com.eyther.lumbridge.games.catrunner.presentation.components.CatRunnerCard
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.duststorm.presentation.components.DustStormCard
import com.eyther.lumbridge.games.hub.domain.model.HighScoreDomain
import com.eyther.lumbridge.games.hub.generated.resources.Res
import com.eyther.lumbridge.games.hub.generated.resources.games
import com.eyther.lumbridge.games.hub.generated.resources.games_description
import com.eyther.lumbridge.games.hub.generated.resources.games_engine
import com.eyther.lumbridge.games.hub.generated.resources.high_scores
import com.eyther.lumbridge.games.hub.generated.resources.turn_music_off
import com.eyther.lumbridge.games.hub.generated.resources.turn_music_on
import com.eyther.lumbridge.games.hub.generated.resources.turn_sound_off
import com.eyther.lumbridge.games.hub.generated.resources.turn_sound_on
import com.eyther.lumbridge.games.hub.presentation.navigation.GamesDestination
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesOverviewHostViewModelContract
import com.eyther.lumbridge.games.nestguard.presentation.components.NestGuardCard
import com.eyther.lumbridge.games.quietcolours.presentation.components.QuietColoursCard
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.GalleryScreenViewModelContract
import com.eyther.lumbridge.games.shedwar.presentation.components.WarOfTheShedsCard
import com.eyther.lumbridge.games.sockmatch.presentation.components.SockMatchCard
import com.eyther.lumbridge.games.tidyup.presentation.components.TidyUpCard
import com.eyther.lumbridge.games.upstairs.presentation.components.UpTheStairsCard
import org.jetbrains.compose.resources.stringResource

/** Each game brings its own card and keeps it up to date. The page adds the records. */
@Composable
internal fun GamesPage(
    viewModel: GamesOverviewHostViewModelContract,
    quietColoursViewModel: GalleryScreenViewModelContract,
    onBack: () -> Unit,
    onGame: (game: GamesDestination) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val records = state.highScores.associate { it.game to it.scores.firstOrNull() }
    GameScaffold(
        title = stringResource(Res.string.games),
        onBack = onBack,
        // Here the noises and the music have a switch each.
        showsSoundControl = false,
        actions = {
            MusicSwitch(on = state.musicOn, onTurned = viewModel::onMusicTurned)
            SoundSwitch(on = state.soundOn, onTurned = viewModel::onSoundTurned)
        },
    ) { padding ->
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
            item(key = "high_scores") {
                GroupedSurface {
                    NavigationRow(
                        modifier = Modifier.testTag("open_high_scores"),
                        title = stringResource(Res.string.high_scores),
                        glyph = Glyph.TROPHY,
                        onClick = { onGame(GamesDestination.HighScores) },
                    )
                }
            }
            item(key = "quiet_colours") {
                WithRecord(game = GameDomain.QUIET_COLOURS, records = records) {
                    QuietColoursCard(
                        viewModel = quietColoursViewModel,
                        onClick = { onGame(GamesDestination.QuietColours) },
                    )
                }
            }
            item(key = "nest_guard") {
                WithRecord(game = GameDomain.NEST_GUARD, records = records) {
                    NestGuardCard(onClick = { onGame(GamesDestination.NestGuard) })
                }
            }
            item(key = "button_box") {
                WithRecord(game = GameDomain.BUTTON_BOX, records = records) {
                    ButtonBoxCard(onClick = { onGame(GamesDestination.ButtonBox) })
                }
            }
            item(key = "dust_storm") {
                WithRecord(game = GameDomain.DUST_STORM, records = records) {
                    DustStormCard(onClick = { onGame(GamesDestination.DustStorm) })
                }
            }
            item(key = "up_the_stairs") {
                WithRecord(game = GameDomain.UP_THE_STAIRS, records = records) {
                    UpTheStairsCard(onClick = { onGame(GamesDestination.UpTheStairs) })
                }
            }
            item(key = "war_of_the_sheds") {
                WithRecord(game = GameDomain.WAR_OF_THE_SHEDS, records = records) {
                    WarOfTheShedsCard(onClick = { onGame(GamesDestination.WarOfTheSheds) })
                }
            }
            item(key = "sock_match") {
                WithRecord(game = GameDomain.SOCK_MATCH, records = records) {
                    SockMatchCard(onClick = { onGame(GamesDestination.SockMatch) })
                }
            }
            item(key = "tidy_up") {
                WithRecord(game = GameDomain.TIDY_UP, records = records) {
                    TidyUpCard(onClick = { onGame(GamesDestination.TidyUp) })
                }
            }
            item(key = "cat_runner") {
                WithRecord(game = GameDomain.CAT_RUNNER, records = records) {
                    CatRunnerCard(onClick = { onGame(GamesDestination.CatRunner) })
                }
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

@Composable
private fun WithRecord(
    game: GameDomain,
    records: Map<GameDomain, HighScoreDomain?>,
    card: @Composable () -> Unit,
) {
    val record = records[game]
    Column {
        card()
        if (record != null) RecordLine(game = game, record = record)
    }
}

@Composable
private fun SoundSwitch(on: Boolean, onTurned: () -> Unit) {
    val label = stringResource(if (on) Res.string.turn_sound_off else Res.string.turn_sound_on)
    IconButton(
        modifier = Modifier.testTag("games_sound").semantics { contentDescription = label },
        onClick = onTurned,
    ) {
        LoomIcon(glyph = if (on) Glyph.SOUND else Glyph.SOUND_OFF, decorative = true)
    }
}

@Composable
private fun MusicSwitch(on: Boolean, onTurned: () -> Unit) {
    val label = stringResource(if (on) Res.string.turn_music_off else Res.string.turn_music_on)
    IconButton(
        modifier = Modifier.testTag("games_music").semantics { contentDescription = label },
        onClick = onTurned,
    ) {
        LoomIcon(glyph = if (on) Glyph.MUSIC else Glyph.MUSIC_OFF, decorative = true)
    }
}
