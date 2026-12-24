package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.buy
import com.eyther.lumbridge.games.upstairs.generated.resources.too_dear
import org.jetbrains.compose.resources.stringResource

/** @param full says why there is no room for it. Null when there is. */
@Composable
internal fun BuyButton(price: Int, affordable: Boolean, full: String?, onBuy: () -> Unit) =
    LoomButton(
        modifier = Modifier.fillMaxWidth().testTag("stairs_buy"),
        text = when {
            full != null -> full
            affordable -> stringResource(Res.string.buy, price)
            else -> stringResource(Res.string.too_dear, price)
        },
        enabled = affordable && full == null,
        onClick = onBuy,
    )
