package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.price
import org.jetbrains.compose.resources.stringResource

/** What it costs, and pays it. Closed while there are not enough fish. */
@Composable
internal fun PriceButton(
    name: String,
    price: Int,
    fish: Int,
    tag: String,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(Res.string.price, price)
    LoomButton(
        modifier = modifier
            .testTag(tag)
            .semantics { contentDescription = "$name, $label" },
        text = label,
        onClick = onBuy,
        enabled = fish >= price,
        compact = true,
    )
}

/** For what is already yours. */
@Composable
internal fun UseButton(
    name: String,
    label: String,
    tag: String,
    onUse: () -> Unit,
    modifier: Modifier = Modifier,
) = LoomTonalButton(
    modifier = modifier
        .testTag(tag)
        .semantics { contentDescription = "$name, $label" },
    text = label,
    onClick = onUse,
    compact = true,
)
