package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.theme.LocalVeil

private const val FACTS_PER_ROW = 2
private val WidestResults = 420.dp

/** How it went, over the board it was played on. */
@Composable
fun GameResults(
    title: String,
    text: String,
    facts: List<GameFact>,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LocalVeil.current)
            // Taps stop here instead of reaching the board.
            .pointerInput(Unit) { detectTapGestures() }
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(
            space = 10.dp,
            alignment = Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GameHeading(
            title = title,
            text = text,
            large = true,
            colour = Color.White,
            softColour = Color.White,
        )
        for (row in facts.chunked(FACTS_PER_ROW)) {
            Row(
                modifier = Modifier.widthIn(max = WidestResults),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (fact in row) FactCard(modifier = Modifier.weight(1f), fact = fact)
            }
        }
        Column(
            modifier = Modifier.widthIn(max = WidestResults),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
private fun FactCard(fact: GameFact, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(20.dp),
            )
            .padding(horizontal = LoomSpacing.content, vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Text(
            text = fact.value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = fact.label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
