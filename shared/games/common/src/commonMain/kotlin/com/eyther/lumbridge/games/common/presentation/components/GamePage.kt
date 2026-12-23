package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private val PictureHeight = 180.dp
private val PictureShape = RoundedCornerShape(28.dp)

/**
 * A page of a game's menus: its name in the middle, rows below it and the main button at the end.
 *
 * @param picture is for the first page of a game, which has more room for its name.
 */
@Composable
fun GamePage(
    title: String,
    text: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    picture: (@Composable (modifier: Modifier) -> Unit)? = null,
    buttons: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    GameScaffold(title = "", onBack = onBack, actions = actions) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = LoomSpacing.content)
                    .padding(bottom = LoomSpacing.content),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                picture?.invoke(
                    Modifier.fillMaxWidth().height(PictureHeight).clip(PictureShape),
                )
                GameHeading(title = title, text = text, large = picture != null)
                content()
            }
            if (buttons != null) {
                Column(
                    modifier = Modifier.padding(LoomSpacing.content),
                    verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
                    content = buttons,
                )
            }
        }
    }
}
