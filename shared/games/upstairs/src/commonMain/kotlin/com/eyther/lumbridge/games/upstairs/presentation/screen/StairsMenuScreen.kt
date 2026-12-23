package com.eyther.lumbridge.games.upstairs.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.best_climb
import com.eyther.lumbridge.games.upstairs.generated.resources.carry_on
import com.eyther.lumbridge.games.upstairs.generated.resources.creaks
import com.eyther.lumbridge.games.upstairs.generated.resources.gave_up
import com.eyther.lumbridge.games.upstairs.generated.resources.gave_up_text
import com.eyther.lumbridge.games.upstairs.generated.resources.go_up
import com.eyther.lumbridge.games.upstairs.generated.resources.hardest_hit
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
import com.eyther.lumbridge.games.upstairs.presentation.components.HouseRow
import com.eyther.lumbridge.games.upstairs.presentation.components.LeaveClimbDialog
import com.eyther.lumbridge.games.upstairs.presentation.components.PageWidth
import com.eyther.lumbridge.games.upstairs.presentation.components.StaircasePicture
import com.eyther.lumbridge.games.upstairs.presentation.text.creaksText
import com.eyther.lumbridge.games.upstairs.presentation.text.goalText
import com.eyther.lumbridge.games.upstairs.presentation.text.name
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.playsText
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
        sprites = sprites,
        onBack = onBack,
        onHero = viewModel::onHeroPicked,
        onCreaks = viewModel::onCreaks,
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
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onHero: (hero: HeroDomain) -> Unit,
    onCreaks: () -> Unit,
    onUnlocks: () -> Unit,
    onCarryOn: () -> Unit,
    onStart: (daily: Boolean) -> Unit,
) {
    // Whether today's climb was asked for while another is under way. Null when nothing was.
    var asking by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val start = { daily: Boolean -> if (saved == null) onStart(daily) else asking = daily }
    GameScaffold(title = stringResource(Res.string.title), onBack = onBack) { padding ->
        if (sprites == null || today == null) return@GameScaffold
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MenuContent(
                modifier = Modifier.weight(1f).widthIn(max = PageWidth),
                record = record,
                today = today,
                sprites = sprites,
                onHero = onHero,
                onDaily = { start(true) },
                onCreaks = onCreaks,
                onUnlocks = onUnlocks,
            )
            MenuActions(
                modifier = Modifier.widthIn(max = PageWidth),
                underWay = saved != null,
                onCarryOn = onCarryOn,
                onNew = { start(false) },
            )
        }
    }
    val daily = asking
    if (saved != null && daily != null) {
        LeaveClimbDialog(
            climb = saved,
            onStartOver = {
                asking = null
                onStart(daily)
            },
            onKeep = { asking = null },
        )
    }
}

@Composable
private fun MenuContent(
    record: StairsRecordDomain,
    today: LocalDate,
    sprites: SpriteSheet,
    onHero: (hero: HeroDomain) -> Unit,
    onDaily: () -> Unit,
    onCreaks: () -> Unit,
    onUnlocks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .testTag("stairs_menu")
            .padding(LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        StaircasePicture(
            modifier = Modifier.fillMaxWidth().height(170.dp).clip(MaterialTheme.shapes.large),
            hero = record.hero,
            floor = 0,
            sprites = sprites,
        )
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.intro),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        for (hero in HeroDomain.entries) {
            HeroRow(hero = hero, record = record, sprites = sprites, onHero = onHero)
        }
        DailyRow(record = record, today = today, sprites = sprites, onDaily = onDaily)
        if (record.wins > 0) {
            HouseRow(
                modifier = Modifier.testTag("stairs_creaks"),
                name = stringResource(Res.string.creaks, record.creaks),
                text = creaksText(record.creaks),
                onClick = onCreaks,
            )
        }
        HouseRow(
            modifier = Modifier.testTag("stairs_unlocks"),
            name = stringResource(Res.string.gave_up),
            text = stringResource(
                Res.string.gave_up_text,
                record.unlocked.size,
                UnlockDomain.entries.size,
            ),
            onClick = onUnlocks,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
            Fact(name = stringResource(Res.string.best_climb), value = record.best.toString())
            Fact(
                name = stringResource(Res.string.hardest_hit),
                value = record.hardestHit.toString(),
            )
        }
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
    val goal = UnlockDomain.entries.firstOrNull { it.hero == hero }?.goalText
    HouseRow(
        modifier = Modifier.testTag("stairs_hero_${hero.name.lowercase()}"),
        name = stringResource(hero.nameText),
        text = if (here || goal == null) {
            stringResource(hero.playsText)
        } else {
            stringResource(Res.string.to_find_them, stringResource(goal))
        },
        picture = { DrawnPicture(sprites = sprites, picture = hero.picture) },
        selected = record.hero == hero,
        enabled = here,
        onClick = { onHero(hero) },
    )
}

@Composable
private fun DailyRow(
    record: StairsRecordDomain,
    today: LocalDate,
    sprites: SpriteSheet,
    onDaily: () -> Unit,
) {
    val done = record.daily
    HouseRow(
        modifier = Modifier.testTag("stairs_today"),
        name = stringResource(Res.string.todays_stairs),
        text = if (done != null && done.day == today) {
            stringResource(Res.string.todays_stairs_done, done.stairs)
        } else {
            stringResource(Res.string.todays_stairs_text)
        },
        picture = { DrawnPicture(sprites = sprites, picture = Picture("candle")) },
        onClick = onDaily,
    )
}

@Composable
private fun MenuActions(
    underWay: Boolean,
    onCarryOn: () -> Unit,
    onNew: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.small),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("stairs_go"),
            text = stringResource(if (underWay) Res.string.carry_on else Res.string.go_up),
            onClick = if (underWay) onCarryOn else onNew,
        )
        if (underWay) {
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_new"),
                text = stringResource(Res.string.new_climb),
                onClick = onNew,
            )
        }
    }
}
