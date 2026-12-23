package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

// Scroll clearance for a 60 dp action with its surrounding content gap.
val FloatingActionContentPadding = 92.dp

private val AddFabSize = 60.dp
private val AddFabIconSize = 28.dp

/** The plus over a tab, for the one thing people add there. [label] is for screen readers. */
@Composable
fun AddFab(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingActionButton(
        modifier = modifier.size(AddFabSize).semantics { contentDescription = label },
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        containerColor = LoomColors.action,
        contentColor = LoomColors.onAction,
    ) {
        LoomIcon(
            modifier = Modifier.size(AddFabIconSize),
            glyph = Glyph.PLUS,
            decorative = true,
            tint = LoomColors.onAction,
        )
    }
}

/** One labelled primary add action. The Screen positions it inside its host-consumed insets. */
@Composable
fun ActionFab(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingActionButton(
        modifier = modifier,
        onClick = onClick,
        shape = CircleShape,
        containerColor = LoomColors.action,
        contentColor = LoomColors.onAction,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = LoomSpacing.content),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LoomIcon(
                glyph = Glyph.PLUS,
                decorative = true,
                tint = LoomColors.onAction,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 15.sp,
            )
        }
    }
}
