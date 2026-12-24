package com.eyther.lumbridge.games.upstairs.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DailyClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.best_climb
import com.eyther.lumbridge.games.upstairs.generated.resources.best_hand
import com.eyther.lumbridge.games.upstairs.generated.resources.carry_on
import com.eyther.lumbridge.games.upstairs.generated.resources.gave_up
import com.eyther.lumbridge.games.upstairs.generated.resources.gave_up_text
import com.eyther.lumbridge.games.upstairs.generated.resources.go_up
import com.eyther.lumbridge.games.upstairs.generated.resources.intro
import com.eyther.lumbridge.games.upstairs.generated.resources.new_climb
import com.eyther.lumbridge.games.upstairs.generated.resources.title
import com.eyther.lumbridge.games.upstairs.generated.resources.to_find_them
import com.eyther.lumbridge.games.upstairs.generated.resources.todays_stairs
import com.eyther.lumbridge.games.upstairs.generated.resources.todays_stairs_done
import com.eyther.lumbridge.games.upstairs.generated.resources.todays_stairs_text
import com.eyther.lumbridge.games.upstairs.presentation.board.Picture
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.components.DrawnPicture
import com.eyther.lumbridge.games.upstairs.presentation.components.Fact
import com.eyther.lumbridge.games.upstairs.presentation.components.LeaveClimbDialog
import com.eyther.lumbridge.games.upstairs.presentation.components.StaircasePicture
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import com.eyther.lumbridge.games.upstairs.presentation.text.goalText
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsScreenViewModelContract
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun StairsMenuScreen(
    viewModel: StairsScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onUnlocks: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    StairsMenuInnerScreen(
        record = state.record,
        saved = state.saved,
        today = state.today,
        todaysHero = state.todaysHero,
        sprites = sprites,
        onBack = onBack,
        onHero = viewModel::onHeroPicked,
        onUnlocks = onUnlocks,
        onCarryOn = {
            viewModel.onCarriedOn()
            onPlay()
        },
        onStart = { daily ->
            if (daily) viewModel.onDailyClimbStarted() else viewModel.onClimbStarted()
            onPlay()
        },
    )
}

@Composable
private fun StairsMenuInnerScreen(
    record: StairsRecordDomain,
    saved: ClimbDomain?,
    today: LocalDate?,
    todaysHero: HeroDomain?,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onHero: (hero: HeroDomain) -> Unit,
    onUnlocks: () -> Unit,
    onCarryOn: () -> Unit,
    onStart: (daily: Boolean) -> Unit,
) {
    // Whether today's climb was asked for while another is under way. Null when nothing was.
    var asking by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val start = { daily: Boolean -> if (saved == null) onStart(daily) else asking = daily }
    if (sprites == null || today == null || todaysHero == null) return
    GamePage(
        modifier = Modifier.testTag("stairs_menu"),
        title = stringResource(Res.string.title),
        text = stringResource(Res.string.intro),
        onBack = onBack,
        picture = { modifier ->
            StaircasePicture(modifier = modifier, hero = record.hero, sprites = sprites)
        },
        buttons = {
            MenuButtons(
                stair = saved?.stair,
                onCarryOn = onCarryOn,
                onNew = { start(false) },
            )
        },
    ) {
        for (hero in HeroDomain.entries) {
            HeroRow(hero = hero, record = record, sprites = sprites, onHero = onHero)
        }
        DailyRow(
            daily = record.daily,
            today = today,
            hero = todaysHero,
            sprites = sprites,
            onDaily = { start(true) },
        )
        GameRow(
            modifier = Modifier.testTag("stairs_unlocks"),
            title = stringResource(Res.string.gave_up),
            text = stringResource(
                Res.string.gave_up_text,
                record.unlocked.size,
                UnlockDomain.entries.size,
            ),
            onClick = onUnlocks,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
            Fact(name = stringResource(Res.string.best_climb), value = record.best.toString())
            Fact(name = stringResource(Res.string.best_hand), value = bigNumber(record.bestHand))
        }
    }
    val daily = asking
    if (saved != null && daily != null) {
        LeaveClimbDialog(
            stair = saved.stair,
            onStartOver = {
                asking = null
                onStart(daily)
            },
            onKeep = { asking = null },
        )
    }
}

@Composable
private fun HeroRow(
    hero: HeroDomain,
    record: StairsRecordDomain,
    sprites: SpriteSheet,
    onHero: (hero: HeroDomain) -> Unit,
) {
    val here = record.has(hero)
    val unlock = UnlockDomain.entries.firstOrNull { it.hero == hero }
    val chosen = record.hero == hero
    GameRow(
        modifier = Modifier
            .testTag("stairs_hero_${hero.name.lowercase()}")
            .semantics { selected = chosen },
        title = stringResource(hero.words.name),
        text = if (here || unlock == null) {
            stringResource(hero.words.does)
        } else {
            stringResource(Res.string.to_find_them, goalText(unlock))
        },
        picture = { modifier ->
            DrawnPicture(modifier = modifier, sprites = sprites, picture = hero.picture)
        },
        marked = chosen,
        enabled = here,
        onClick = { onHero(hero) },
    )
}

@Composable
private fun DailyRow(
    daily: DailyClimbDomain?,
    today: LocalDate,
    hero: HeroDomain,
    sprites: SpriteSheet,
    onDaily: () -> Unit,
) {
    val name = stringResource(hero.words.name)
    GameRow(
        modifier = Modifier.testTag("stairs_today"),
        title = stringResource(Res.string.todays_stairs),
        text = if (daily != null && daily.day == today) {
            stringResource(Res.string.todays_stairs_done, daily.stairs, name)
        } else {
            stringResource(Res.string.todays_stairs_text, name)
        },
        picture = { modifier ->
            DrawnPicture(modifier = modifier, sprites = sprites, picture = Picture("candle"))
        },
        onClick = onDaily,
    )
}

/** @param stair where the climb under way is. Null when there is none. */
@Composable
private fun MenuButtons(stair: Int?, onCarryOn: () -> Unit, onNew: () -> Unit) {
    LoomButton(
        modifier = Modifier.fillMaxWidth().testTag("stairs_go"),
        text = if (stair == null) {
            stringResource(Res.string.go_up)
        } else {
            stringResource(Res.string.carry_on, stair)
        },
        onClick = if (stair == null) onNew else onCarryOn,
    )
    if (stair != null) {
        LoomSecondaryButton(
            modifier = Modifier.fillMaxWidth().testTag("stairs_new"),
            text = stringResource(Res.string.new_climb),
            onClick = onNew,
        )
    }
}
