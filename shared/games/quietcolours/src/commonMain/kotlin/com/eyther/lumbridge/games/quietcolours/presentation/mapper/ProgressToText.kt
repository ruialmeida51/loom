package com.eyther.lumbridge.games.quietcolours.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.picture_done
import com.eyther.lumbridge.games.quietcolours.generated.resources.picture_new
import com.eyther.lumbridge.games.quietcolours.generated.resources.picture_percent
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PaintingDomain.progressText(): String = when {
    finished -> stringResource(Res.string.picture_done)
    painted.isEmpty() -> stringResource(Res.string.picture_new)
    else -> stringResource(Res.string.picture_percent, percent)
}
