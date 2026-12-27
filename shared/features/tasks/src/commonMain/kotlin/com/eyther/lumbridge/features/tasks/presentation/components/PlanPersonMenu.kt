package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.SelectorButton
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenu
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.plan_everyone
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** Whose plan is on show: everyone's, or one person's. */
@Composable
internal fun PlanPersonMenu(
    people: ImmutableList<MemberDomain>,
    userId: String,
    personId: String?,
    onPerson: (memberId: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val everyone = stringResource(Res.string.plan_everyone)
    SelectorButton(
        modifier = modifier.testTag("plan_people"),
        text = people.firstOrNull { it.id == personId }?.let { nameOf(it, userId) } ?: everyone,
        color = MaterialTheme.colorScheme.primary,
        textStyle = MaterialTheme.typography.titleMedium,
        onClick = { expanded = true },
    ) {
        LoomMenu(expanded = expanded, onDismiss = { expanded = false }) {
            LoomMenuItem(
                modifier = Modifier.testTag("plan_person_no_person"),
                text = everyone,
                selected = personId == null,
                onClick = {
                    expanded = false
                    onPerson(null)
                },
            )
            people.forEach { member ->
                LoomMenuItem(
                    modifier = Modifier.testTag("plan_person_${member.name}"),
                    text = nameOf(member = member, userId = userId),
                    selected = member.id == personId,
                    onClick = {
                        expanded = false
                        onPerson(member.id)
                    },
                )
            }
        }
    }
}
