package com.eyther.lumbridge.core.presentation.components.toolbar

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.ic_arrow_back
import org.jetbrains.compose.resources.painterResource

/** @param label Null when the button around it already has one. */
@Composable
fun BackIcon(modifier: Modifier = Modifier, label: String? = null) {
    Icon(
        modifier = modifier,
        painter = painterResource(Res.drawable.ic_arrow_back),
        contentDescription = label,
    )
}
