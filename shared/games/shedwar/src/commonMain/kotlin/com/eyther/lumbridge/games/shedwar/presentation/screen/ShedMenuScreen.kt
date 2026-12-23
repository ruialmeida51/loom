package com.eyther.lumbridge.games.shedwar.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.FeudDomain
import com.eyther.lumbridge.games.shedwar.domain.model.FighterDomain
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.carry_on
import com.eyther.lumbridge.games.shedwar.generated.resources.intro
import com.eyther.lumbridge.games.shedwar.generated.resources.never_won
import com.eyther.lumbridge.games.shedwar.generated.resources.quickest
import com.eyther.lumbridge.games.shedwar.generated.resources.street
import com.eyther.lumbridge.games.shedwar.generated.resources.street_best
import com.eyther.lumbridge.games.shedwar.generated.resources.street_closed
import com.eyther.lumbridge.games.shedwar.generated.resources.street_next
import com.eyther.lumbridge.games.shedwar.generated.resources.street_text
import com.eyther.lumbridge.games.shedwar.generated.resources.title
import com.eyther.lumbridge.games.shedwar.presentation.board.sprite
import com.eyther.lumbridge.games.shedwar.presentation.components.GardenPicture
import com.eyther.lumbridge.games.shedwar.presentation.components.LeaveWarDialog
import com.eyther.lumbridge.games.shedwar.presentation.components.MaxWidth
import com.eyther.lumbridge.games.shedwar.presentation.components.WarRow
import com.eyther.lumbridge.games.shedwar.presentation.text.nameText
import com.eyther.lumbridge.games.shedwar.presentation.text.text
import com.eyther.lumbridge.games.shedwar.presentation.text.time
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.ShedScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun ShedMenuScreen(
    viewModel: ShedScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onPlay: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    ShedMenuInnerScreen(
        loading = state.loading,
        record = state.record,
        underWay = state.underWay,
        sprites = sprites,
        onBack = onBack,
        onCarryOn = onPlay,
        onFeud = { feud ->
            viewModel.onFeudStarted(feud)
            onPlay()
        },
        onStreet = {
            viewModel.onStreetStarted()
            onPlay()
        },
    )
}

@Composable
private fun ShedMenuInnerScreen(
    loading: Boolean,
    record: ShedRecordDomain,
    underWay: Boolean,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onCarryOn: () -> Unit,
    onFeud: (feud: FeudDomain) -> Unit,
    onStreet: () -> Unit,
) {
    // The war that was asked for while another is still going on.
    var asked by remember { mutableStateOf<(() -> Unit)?>(null) }
    val start = { war: () -> Unit -> if (underWay) asked = war else war() }
    GameScaffold(title = stringResource(Res.string.title), onBack = onBack) { padding ->
        if (sprites == null || loading) return@GameScaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .testTag("shed_menu_content")
                .padding(LoomSpacing.content),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = MaxWidth),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            ) {
                Introduction(sprites)
                if (underWay) {
                    LoomButton(
                        modifier = Modifier.fillMaxWidth().testTag("shed_carry_on"),
                        text = stringResource(Res.string.carry_on),
                        onClick = onCarryOn,
                    )
                }
                for (feud in FeudDomain.entries) {
                    FeudRow(
                        feud = feud,
                        quickest = record.quickest[feud],
                        sprites = sprites,
                        onClick = { start { onFeud(feud) } },
                    )
                }
                StreetRow(record = record, sprites = sprites, onClick = { start(onStreet) })
            }
        }
    }
    asked?.let { war ->
        LeaveWarDialog(
            onStartOver = {
                asked = null
                war()
            },
            onKeep = { asked = null },
        )
    }
}

@Composable
private fun Introduction(sprites: SpriteSheet) {
    GardenPicture(
        modifier = Modifier.fillMaxWidth().height(190.dp).clip(MaterialTheme.shapes.large),
        sprites = sprites,
        age = AgeDomain.STONE,
    )
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(Res.string.intro),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun FeudRow(
    feud: FeudDomain,
    quickest: Int?,
    sprites: SpriteSheet,
    onClick: () -> Unit,
) {
    WarRow(
        modifier = Modifier.testTag("shed_feud_${feud.name.lowercase()}"),
        name = stringResource(feud.nameText),
        text = stringResource(feud.text),
        record = if (quickest != null) {
            stringResource(Res.string.quickest, time(quickest))
        } else {
            stringResource(Res.string.never_won)
        },
        sprites = sprites,
        sprite = when (feud) {
            FeudDomain.SQUABBLE -> FighterDomain.DAMP_NEWT
            FeudDomain.FEUD -> FighterDomain.EMPTY_ARMOUR
            FeudDomain.WAR -> FighterDomain.ANGRY_CABINET
        }.sprite,
        onClick = onClick,
    )
}

@Composable
private fun StreetRow(record: ShedRecordDomain, sprites: SpriteSheet, onClick: () -> Unit) {
    val street = record.street
    WarRow(
        modifier = Modifier.testTag("shed_street"),
        name = stringResource(Res.string.street),
        text = stringResource(
            if (record.streetOpen) Res.string.street_text else Res.string.street_closed,
        ),
        record = when {
            !record.streetOpen -> ""
            street != null ->
                stringResource(Res.string.street_next, street.number, record.bestStreet)
            else -> stringResource(Res.string.street_best, record.bestStreet)
        },
        sprites = sprites,
        sprite = FighterDomain.LONG_LEGS.sprite,
        enabled = record.streetOpen,
        onClick = onClick,
    )
}
