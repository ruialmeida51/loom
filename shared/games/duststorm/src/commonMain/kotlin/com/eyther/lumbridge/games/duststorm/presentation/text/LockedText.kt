package com.eyther.lumbridge.games.duststorm.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.to_find
import org.jetbrains.compose.resources.stringResource

/** What still has to be done for [find], or null when there is nothing left to do. */
@Composable
internal fun lockedText(find: StormFindDomain?, save: StormSaveDomain): String? =
    if (find == null || save.has(find)) {
        null
    } else {
        stringResource(Res.string.to_find, stringResource(find.deedText))
    }
