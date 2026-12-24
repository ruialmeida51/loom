package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.SegmentedTab
import com.eyther.lumbridge.core.presentation.components.SegmentedTabs
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.handValue
import com.eyther.lumbridge.games.upstairs.domain.climb.played
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.deck_spoken
import com.eyther.lumbridge.games.upstairs.generated.resources.deck_tab
import com.eyther.lumbridge.games.upstairs.generated.resources.deck_text
import com.eyther.lumbridge.games.upstairs.generated.resources.hands_tab
import com.eyther.lumbridge.games.upstairs.generated.resources.hands_title
import com.eyther.lumbridge.games.upstairs.generated.resources.level_played
import com.eyther.lumbridge.games.upstairs.generated.resources.quick
import com.eyther.lumbridge.games.upstairs.generated.resources.quick_text
import com.eyther.lumbridge.games.upstairs.generated.resources.secret_hand
import com.eyther.lumbridge.games.upstairs.generated.resources.secret_hand_text
import com.eyther.lumbridge.games.upstairs.presentation.board.PointsBright
import com.eyther.lumbridge.games.upstairs.presentation.board.TimesBright
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

private const val CARDS_IN_ROW = 13

/** What makes a hand and what each is worth, and the deck as it is now. */
@Composable
internal fun HandsSheet(
    climb: ClimbDomain,
    record: StairsRecordDomain,
    sprites: SpriteSheet,
    onQuick: (quick: Boolean) -> Unit,
    onClose: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    HouseSheet(
        modifier = Modifier.testTag("stairs_hands_sheet"),
        title = stringResource(Res.string.hands_title),
        onClose = onClose,
    ) {
        SegmentedTabs(
            tabs = listOf(
                SegmentedTab(
                    label = stringResource(Res.string.hands_tab),
                    tag = "stairs_hands_tab",
                ),
                SegmentedTab(
                    label = stringResource(Res.string.deck_tab),
                    tag = "stairs_deck_tab",
                ),
            ),
            selectedIndex = tab,
            onSelect = { tab = it },
        )
        if (tab == 0) {
            for (kind in HandKindDomain.entries.reversed()) {
                if (kind.secret && kind !in record.secrets) continue
                HandRow(climb = climb, kind = kind, sprites = sprites)
            }
            if (record.secrets.size < HandKindDomain.entries.count { it.secret }) SecretRow()
            SwitchRow(
                modifier = Modifier.testTag("stairs_quick"),
                title = stringResource(Res.string.quick),
                description = stringResource(Res.string.quick_text),
                checked = record.quick,
                onCheckedChange = onQuick,
            )
        } else {
            Deck(climb = climb, sprites = sprites)
        }
    }
}

@Composable
private fun HandRow(climb: ClimbDomain, kind: HandKindDomain, sprites: SpriteSheet) {
    val level = climb.level(kind)
    val value = handValue(kind = kind, level = level)
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ExampleHand(kind = kind, sprites = sprites, width = 25.dp)
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(kind.nameText),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(Res.string.level_played, level, climb.played[kind] ?: 0),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = value.points.toString(),
            style = MaterialTheme.typography.titleSmall,
            color = PointsBright,
        )
        Text(text = "×", style = MaterialTheme.typography.titleSmall)
        Text(
            text = value.multiplier.toString(),
            style = MaterialTheme.typography.titleSmall,
            color = TimesBright,
        )
    }
}

@Composable
private fun SecretRow() {
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Text(
            text = stringResource(Res.string.secret_hand),
            style = MaterialTheme.typography.titleSmall,
        )
        Text(
            text = stringResource(Res.string.secret_hand_text),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Deck(climb: ClimbDomain, sprites: SpriteSheet) {
    SheetText(stringResource(Res.string.deck_text, climb.pile.size, climb.deck.size))
    for (suit in HeroDomain.entries) {
        val cards = climb.deck.filter { it.suit == suit }.sortedByDescending { it.rank }
        val name = stringResource(suit.words.name)
        val left = cards.filter { it.id in climb.pile }
        val ranks = left.map { stringResource(it.rank.words.name) }.joinToString()
        val spoken = stringResource(Res.string.deck_spoken, name, ranks)
        BoxWithConstraints(
            Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken },
        ) {
            val width = ((maxWidth - 2.dp * (CARDS_IN_ROW - 1)) / CARDS_IN_ROW)
                .coerceAtMost(34.dp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                for (card in cards) {
                    CardFace(
                        card = card,
                        width = width,
                        sprites = sprites,
                        ignored = card.id !in climb.pile,
                    )
                }
            }
        }
    }
}
