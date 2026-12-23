package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.plan_kind_all
import com.eyther.lumbridge.features.tasks.generated.resources.plan_kind_bills
import com.eyther.lumbridge.features.tasks.generated.resources.plan_kind_chores
import com.eyther.lumbridge.features.tasks.presentation.model.PlanKindUi
import org.jetbrains.compose.resources.stringResource

/** What the plan shows. Everything it can hold is on one row, so the choice is a single tap. */
@Composable
internal fun PlanKindChips(
    selected: PlanKindUi,
    onKind: (kind: PlanKindUi) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        PlanKindUi.entries.forEach { kind ->
            PillChip(
                modifier = Modifier.testTag("plan_kind_${kind.name.lowercase()}"),
                text = stringResource(
                    when (kind) {
                        PlanKindUi.ALL -> Res.string.plan_kind_all
                        PlanKindUi.CHORES -> Res.string.plan_kind_chores
                        PlanKindUi.BILLS -> Res.string.plan_kind_bills
                    },
                ),
                selected = kind == selected,
                onClick = { onKind(kind) },
            )
        }
    }
}
