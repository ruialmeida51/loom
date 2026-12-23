package com.eyther.lumbridge.features.household.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.picture.EditablePicture
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomSquircle
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.household_picture_description
import org.jetbrains.compose.resources.stringResource

private val HeaderBadgeSize = 84.dp

/** The household's photo (or initial badge) with a pencil any member can use, and its name. */
@Composable
internal fun HouseholdPictureHeader(
    householdId: String,
    name: String,
    summary: String,
    picturePath: String?,
    enabled: Boolean,
    saving: Boolean,
    onChange: () -> Unit,
    onRemove: () -> Unit,
) {
    val description = stringResource(Res.string.household_picture_description, name)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        EditablePicture(
            modifier = Modifier.testTag("household_picture"),
            description = description,
            shape = LoomSquircle,
            size = HeaderBadgeSize,
            enabled = enabled,
            saving = saving,
            onChoose = onChange,
            onRemove = if (picturePath != null) onRemove else null,
        ) {
            HouseholdBadge(
                id = householdId,
                name = name,
                size = HeaderBadgeSize,
                picturePath = picturePath,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
