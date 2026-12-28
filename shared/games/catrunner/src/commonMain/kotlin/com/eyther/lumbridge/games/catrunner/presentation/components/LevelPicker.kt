package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.catrunner.domain.level.LevelTuning
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LevelBestDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.fish_count
import com.eyther.lumbridge.games.catrunner.generated.resources.golden_count
import com.eyther.lumbridge.games.catrunner.generated.resources.level
import com.eyther.lumbridge.games.catrunner.generated.resources.level_best
import com.eyther.lumbridge.games.catrunner.generated.resources.level_new
import com.eyther.lumbridge.games.catrunner.presentation.board.cardName
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val CardWidth = 128.dp
private val CardHeight = 96.dp
private val CardShape = RoundedCornerShape(18.dp)
private const val PICTURE_SPAN = 72f

/** Every level that is open, with what was brought home from it. */
@Composable
internal fun LevelPicker(
    progress: CatProgressDomain,
    sheet: PixelSheet,
    onLevel: (level: Int) -> Unit,
) {
    val list = rememberLazyListState(
        initialFirstVisibleItemIndex = (progress.level - 2).coerceAtLeast(0),
    )
    // The next levels are chosen while they are played, with this page out of sight.
    LaunchedEffect(progress.level) {
        val isInSight = list.layoutInfo.visibleItemsInfo.any { it.index == progress.level - 1 }
        if (!isInSight) list.scrollToItem((progress.level - 2).coerceAtLeast(0))
    }
    LazyRow(
        modifier = Modifier.selectableGroup(),
        state = list,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        items(count = progress.open, key = { it }) { index ->
            val level = index + 1
            LevelCard(
                level = level,
                best = progress.bests[level],
                isChosen = level == progress.level,
                sheet = sheet,
                onClick = { onLevel(level) },
            )
        }
    }
}

@Composable
private fun LevelCard(
    level: Int,
    best: LevelBestDomain?,
    isChosen: Boolean,
    sheet: PixelSheet,
    onClick: () -> Unit,
) = Column(
    modifier = Modifier
        .width(CardWidth)
        .clip(CardShape)
        .selectable(selected = isChosen, role = Role.RadioButton, onClick = onClick)
        .testTag("level_$level"),
) {
    SpriteImage(
        modifier = Modifier
            .width(CardWidth)
            .height(CardHeight)
            .clip(CardShape)
            .then(
                if (isChosen) {
                    Modifier.border(
                        width = 3.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CardShape,
                    )
                } else {
                    Modifier
                },
            ),
        span = PICTURE_SPAN,
    ) {
        val place = LevelTuning.placeOf(level)
        drawPixels(sheet = sheet, sprite = sheet[place.cardName], at = Offset.Zero, scale = 1f)
    }
    Column(Modifier.padding(horizontal = LoomSpacing.extraSmall, vertical = LoomSpacing.small)) {
        Text(
            text = stringResource(Res.string.level, level),
            style = MaterialTheme.typography.titleSmall,
        )
        Text(
            text = if (best == null) {
                stringResource(Res.string.level_new)
            } else {
                stringResource(
                    Res.string.level_best,
                    pluralStringResource(Res.plurals.fish_count, best.fish, best.fish),
                    pluralStringResource(Res.plurals.golden_count, best.secrets, best.secrets),
                )
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
