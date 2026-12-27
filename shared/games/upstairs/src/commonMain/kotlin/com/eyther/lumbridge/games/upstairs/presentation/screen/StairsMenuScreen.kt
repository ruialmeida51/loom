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
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DailyClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.best_climb
import com.eyther.lumbridge.games.upstairs.generated.resources.best_hand
import com.eyther.lumbridge.games.upstairs.generated.resources.carry_on
import com.eyther.lumbridge.games.upstairs.generated.resources.climbs_with
import com.eyther.lumbridge.games.upstairs.generated.resources.gave_up
import com.eyther.lumbridge.games.upstairs.generated.resources.gave_up_text
import com.eyther.lumbridge.games.upstairs.generated.resources.go_up
import com.eyther.lumbridge.games.upstairs.generated.resources.intro
import com.eyther.lumbridge.games.upstairs.generated.resources.new_climb
import com.eyther.lumbridge.games.upstairs.generated.resources.title
import com.eyther.lumbridge.games.upstairs.generated.resources.todays_stairs
import com.eyther.lumbridge.games.upstairs.generated.resources.todays_stairs_done
import com.eyther.lumbridge.games.upstairs.generated.resources.todays_stairs_text
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.components.Fact
import com.eyther.lumbridge.games.upstairs.presentation.components.HeroSheet
import com.eyther.lumbridge.games.upstairs.presentation.components.LeaveClimbDialog
import com.eyther.lumbridge.games.upstairs.presentation.components.PixelPicture
import com.eyther.lumbridge.games.upstairs.presentation.components.StaircasePicture
import com.eyther.lumbridge.games.upstairs.presentation.components.StairsChoice
import com.eyther.lumbridge.games.upstairs.presentation.components.TroubleSheet
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsHostViewModelContract
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun StairsMenuScreen(
    viewModel: StairsHostViewModelContract,
    sprites: PixelSheet?,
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
        onTrouble = viewModel::onTroublePicked,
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
    sprites: PixelSheet?,
    onBack: () -> Unit,
    onHero: (hero: HeroDomain) -> Unit,
    onTrouble: (trouble: TroubleDomain) -> Unit,
    onUnlocks: () -> Unit,
    onCarryOn: () -> Unit,
    onStart: (daily: Boolean) -> Unit,
) {
    // Whether today's climb was asked for while another is under way. Null when nothing was.
    var asking by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var choosing by rememberSaveable { mutableStateOf<StairsChoice?>(null) }
    val trouble = minOf(record.trouble, record.mostTrouble(record.hero))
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
        GameRow(
            modifier = Modifier.testTag("stairs_hero"),
            title = stringResource(
                Res.string.climbs_with,
                stringResource(record.hero.words.name),
            ),
            text = stringResource(record.hero.words.does),
            picture = { modifier ->
                PixelPicture(modifier = modifier, name = record.hero.picture, sprites = sprites)
            },
            onClick = { choosing = StairsChoice.HERO },
        )
        GameRow(
            modifier = Modifier.testTag("stairs_trouble"),
            title = stringResource(trouble.words.name),
            text = stringResource(trouble.words.does),
            picture = { modifier ->
                PixelPicture(modifier = modifier, name = "guard_sheet", sprites = sprites)
            },
            onClick = { choosing = StairsChoice.TROUBLE },
        )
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
    when (choosing) {
        StairsChoice.HERO -> HeroSheet(
            record = record,
            sprites = sprites,
            onHero = onHero,
            onClose = { choosing = null },
        )
        StairsChoice.TROUBLE -> TroubleSheet(
            record = record,
            onTrouble = onTrouble,
            onClose = { choosing = null },
        )
        null -> Unit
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
private fun DailyRow(
    daily: DailyClimbDomain?,
    today: LocalDate,
    hero: HeroDomain,
    sprites: PixelSheet,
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
            PixelPicture(modifier = modifier, name = "candle", sprites = sprites)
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
