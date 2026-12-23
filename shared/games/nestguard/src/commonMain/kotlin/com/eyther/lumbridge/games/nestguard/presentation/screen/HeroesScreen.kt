package com.eyther.lumbridge.games.nestguard.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.SegmentedTab
import com.eyther.lumbridge.core.presentation.components.SegmentedTabs
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.battle.NestRules
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TrickDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.buttons_label
import com.eyther.lumbridge.games.nestguard.generated.resources.buttons_missing
import com.eyther.lumbridge.games.nestguard.generated.resources.damage_change
import com.eyther.lumbridge.games.nestguard.generated.resources.finds
import com.eyther.lumbridge.games.nestguard.generated.resources.heroes
import com.eyther.lumbridge.games.nestguard.generated.resources.level_up_to
import com.eyther.lumbridge.games.nestguard.generated.resources.tricks
import com.eyther.lumbridge.games.nestguard.presentation.components.ButtonCount
import com.eyther.lumbridge.games.nestguard.presentation.components.FindRow
import com.eyther.lumbridge.games.nestguard.presentation.components.HeroStats
import com.eyther.lumbridge.games.nestguard.presentation.components.HeroTabs
import com.eyther.lumbridge.games.nestguard.presentation.components.TrickPair
import com.eyther.lumbridge.games.nestguard.presentation.components.damageNumber
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardScreenViewModelContract
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardState
import kotlin.math.ceil
import org.jetbrains.compose.resources.stringResource

/** @param startOnTricks opens the tricks instead of the finds. */
@Composable
fun HeroesScreen(
    viewModel: NestGuardScreenViewModelContract,
    sprites: SpriteSheet?,
    startHero: HeroDomain,
    startOnTricks: Boolean,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    var hero by rememberSaveable { mutableStateOf(startHero) }
    var onTricks by rememberSaveable { mutableStateOf(startOnTricks) }
    HeroesInnerScreen(
        state = state,
        sprites = sprites,
        hero = hero,
        onTricks = onTricks,
        onBack = onBack,
        onHero = { hero = it },
        onTab = { index -> onTricks = index == 1 },
        onGear = { gear -> viewModel.onGear(hero = hero, gear = gear) },
        onTrick = viewModel::onTrick,
        onLevelUp = { viewModel.onLevelUp(hero) },
    )
}

@Composable
private fun HeroesInnerScreen(
    state: NestGuardState,
    sprites: SpriteSheet?,
    hero: HeroDomain,
    onTricks: Boolean,
    onBack: () -> Unit,
    onHero: (hero: HeroDomain) -> Unit,
    onTab: (index: Int) -> Unit,
    onGear: (gear: GearDomain) -> Unit,
    onTrick: (trick: TrickDomain) -> Unit,
    onLevelUp: () -> Unit,
) {
    val rules = state.rules
    val progress = state.progress
    GameScaffold(
        title = stringResource(Res.string.heroes),
        onBack = onBack,
        actions = {
            if (sprites != null) {
                ButtonCount(
                    modifier = Modifier.padding(end = LoomSpacing.content),
                    sprites = sprites,
                    buttons = progress.buttons,
                )
            }
        },
    ) { padding ->
        if (rules == null || sprites == null) return@GameScaffold
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .testTag("nest_heroes_content")
                    .padding(LoomSpacing.content),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            ) {
                HeroTabs(
                    progress = progress,
                    rules = rules,
                    selected = hero,
                    sprites = sprites,
                    onSelect = onHero,
                )
                HeroStats(
                    hero = hero,
                    progress = progress.hero(hero),
                    power = rules.power(hero),
                    sprites = sprites,
                )
                SegmentedTabs(
                    tabs = listOf(
                        SegmentedTab(label = stringResource(Res.string.finds), tag = "nest_finds"),
                        SegmentedTab(
                            label = stringResource(Res.string.tricks),
                            tag = "nest_tricks",
                        ),
                    ),
                    selectedIndex = if (onTricks) 1 else 0,
                    onSelect = onTab,
                )
                if (onTricks) {
                    Tricks(hero = hero, progress = progress, rules = rules, onTrick = onTrick)
                } else {
                    Finds(hero = hero, progress = progress, sprites = sprites, onGear = onGear)
                }
            }
            LevelBar(
                hero = hero,
                progress = progress,
                rules = rules,
                onLevelUp = onLevelUp,
            )
        }
    }
}

@Composable
private fun Tricks(
    hero: HeroDomain,
    progress: NestProgressDomain,
    rules: NestRules,
    onTrick: (trick: TrickDomain) -> Unit,
) {
    for (pair in NestTuning.TRICK_LEVELS.indices) {
        TrickPair(
            hero = hero,
            pair = pair,
            progress = progress.hero(hero),
            opensAt = rules.trickLevel(pair),
            onTrick = onTrick,
        )
    }
}

@Composable
private fun Finds(
    hero: HeroDomain,
    progress: NestProgressDomain,
    sprites: SpriteSheet,
    onGear: (gear: GearDomain) -> Unit,
) {
    Column {
        GearDomain.entries.forEachIndexed { index, gear ->
            FindRow(
                modifier = Modifier.cardSegment(
                    first = index == 0,
                    last = index == GearDomain.entries.lastIndex,
                ),
                gear = gear,
                found = gear in progress.found,
                wearer = progress.wearer(gear),
                hero = hero,
                sprites = sprites,
                onWear = { onGear(gear) },
            )
        }
    }
}

@Composable
private fun LevelBar(
    hero: HeroDomain,
    progress: NestProgressDomain,
    rules: NestRules,
    onLevelUp: () -> Unit,
) {
    val cost = rules.levelCost(hero)
    val level = progress.hero(hero).level
    val damage = rules.power(hero).damage
    Column(
        modifier = Modifier.padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("nest_level_up"),
            text = if (progress.buttons >= cost) {
                stringResource(
                    Res.string.level_up_to,
                    level + 1,
                    stringResource(Res.string.buttons_label, gameNumber(cost.toDouble())),
                )
            } else {
                stringResource(
                    Res.string.buttons_missing,
                    gameNumber(ceil(cost - progress.buttons)),
                    level + 1,
                )
            },
            onClick = onLevelUp,
            enabled = progress.buttons >= cost && hero in progress.team,
        )
        Text(
            text = stringResource(
                Res.string.damage_change,
                damageNumber(damage),
                damageNumber(damage * NestTuning.DAMAGE_PER_LEVEL),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
