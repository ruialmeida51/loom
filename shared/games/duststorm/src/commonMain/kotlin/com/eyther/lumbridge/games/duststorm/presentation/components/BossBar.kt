package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.duststorm.presentation.board.LifeRed
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormBossHealth
import org.jetbrains.compose.resources.stringResource

private val BarWidth = 280.dp

@Composable
internal fun BossBar(boss: StormBossHealth, modifier: Modifier = Modifier) {
    FloatingSurface(modifier.width(BarWidth)) {
        Column(
            modifier = Modifier.padding(horizontal = LoomSpacing.content, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(boss.boss.nameText),
                style = MaterialTheme.typography.labelLarge,
            )
            StormBar(part = boss.left, colour = LifeRed)
        }
    }
}
