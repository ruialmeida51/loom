package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.card_description
import com.eyther.lumbridge.games.catrunner.generated.resources.title
import com.eyther.lumbridge.games.catrunner.presentation.board.rememberCatSheet
import com.eyther.lumbridge.games.common.presentation.components.GameCard
import org.jetbrains.compose.resources.stringResource

/** The way into this game from the Games page. */
@Composable
fun CatRunnerCard(onClick: () -> Unit) {
    val sheet = rememberCatSheet()
    GameCard(
        modifier = Modifier.testTag("open_cat_runner"),
        title = stringResource(Res.string.title),
        description = stringResource(Res.string.card_description),
        onClick = onClick,
    ) { modifier ->
        RoofPicture(
            modifier = modifier,
            sheet = sheet,
            progress = CatProgressDomain(),
        )
    }
}
