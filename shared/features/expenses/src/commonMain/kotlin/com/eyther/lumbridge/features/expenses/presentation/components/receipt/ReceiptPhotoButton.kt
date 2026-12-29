package com.eyther.lumbridge.features.expenses.presentation.components.receipt

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenu
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.scan_open
import com.eyther.lumbridge.features.expenses.generated.resources.scan_photo_description
import com.eyther.lumbridge.features.expenses.presentation.model.ReceiptPhotoUi
import org.jetbrains.compose.resources.stringResource

private val ButtonSize = 48.dp

// Taller than wide, as receipts are, without making the amount card any higher.
private val PhotoHeight = 58.dp
private val PhotoBorder = 1.dp

/** A camera in the corner of the amount card, and the photo itself once there is one. */
@Composable
internal fun ReceiptPhotoButton(
    photo: ReceiptPhotoUi?,
    enabled: Boolean,
    cameraSupported: Boolean,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onDiscard: () -> Unit,
    onInvalidPhoto: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.testTag("scan_receipt")) {
        if (photo == null) {
            val description = stringResource(Res.string.scan_open)
            IconButton(
                modifier = Modifier
                    .size(ButtonSize)
                    .semantics { contentDescription = description },
                onClick = { expanded = true },
                enabled = enabled,
                shape = CircleShape,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                LoomIcon(
                    glyph = Glyph.CAMERA,
                    decorative = true,
                    tint = LocalContentColor.current,
                )
            }
        } else {
            val description = stringResource(Res.string.scan_photo_description)
            val shape = MaterialTheme.shapes.small
            Box(
                modifier = Modifier
                    .size(width = ButtonSize, height = PhotoHeight)
                    .clip(shape)
                    .border(
                        width = PhotoBorder,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = shape,
                    )
                    .clickable(enabled = enabled, role = Role.Button) { expanded = true }
                    .semantics { contentDescription = description },
            ) {
                ReceiptImage(
                    modifier = Modifier.size(width = ButtonSize, height = PhotoHeight),
                    photo = photo,
                    contentScale = ContentScale.Crop,
                    onInvalidPhoto = onInvalidPhoto,
                )
            }
        }
        LoomMenu(expanded = expanded, onDismiss = { expanded = false }) {
            ReceiptChoices(
                canView = false,
                canDiscard = photo != null,
                cameraSupported = cameraSupported,
                onDismiss = { expanded = false },
                onView = {},
                onGallery = onGallery,
                onCamera = onCamera,
                onDiscard = onDiscard,
            )
        }
    }
}
