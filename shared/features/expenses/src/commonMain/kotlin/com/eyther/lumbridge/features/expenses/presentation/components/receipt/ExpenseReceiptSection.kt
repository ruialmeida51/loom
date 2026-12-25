package com.eyther.lumbridge.features.expenses.presentation.components.receipt

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ActionProgress
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingRow
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.rememberActionMenuState
import com.eyther.lumbridge.core.presentation.extensions.shimmer
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.generated.resources.form_save
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_add
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_camera
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_delete
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_discard
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_gallery
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_options
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_ready
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_title
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_view
import com.eyther.lumbridge.features.expenses.generated.resources.ui_cancel
import com.eyther.lumbridge.features.expenses.presentation.model.ReceiptPhotoUi
import org.jetbrains.compose.resources.stringResource

// A useful preview without turning expense capture into a photo screen.
private val DraftPreviewHeight = 144.dp
private val ReceiptThumbnailHeight = 58.dp
private val ReceiptThumbnailWidth = 46.dp

/** The receipt of an expense. [header] holds rows that share its card, above it. */
@Composable
internal fun ExpenseReceiptSection(
    photo: ReceiptPhotoUi?,
    attached: Boolean,
    loading: Boolean,
    preparing: Boolean,
    busy: Boolean,
    canManage: Boolean,
    canDelete: Boolean,
    cameraSupported: Boolean,
    showDraftActions: Boolean,
    error: TextResource?,
    onGallery: () -> Unit,
    onCamera: () -> Unit,
    onView: () -> Unit,
    onDiscard: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    onInvalidPhoto: () -> Unit,
    preview: ReceiptPhotoUi? = null,
    previewLoading: Boolean = false,
    header: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        val showsReceipt = loading || canManage || attached || photo != null
        if (header != null || showsReceipt)
            GroupedSurface {
                if (header != null) {
                    header()
                    if (showsReceipt) LoomDivider()
                }
                when {
                    loading -> LoadingRow()
                    showsReceipt ->
                        ReceiptRow(
                            photo = photo,
                            preview = preview,
                            previewLoading = previewLoading,
                            attached = attached,
                            preparing = preparing,
                            busy = busy,
                            canManage = canManage,
                            canDelete = canDelete,
                            cameraSupported = cameraSupported,
                            onGallery = onGallery,
                            onCamera = onCamera,
                            onView = onView,
                            onDiscard = onDiscard,
                            onDelete = onDelete,
                            onInvalidPhoto = onInvalidPhoto,
                        )
                }
            }
        error?.let { message ->
            ErrorNotice(message = message)
            // A chosen photo waits until the receipt it goes over has loaded.
            if ((photo == null || !canManage) && !preparing)
                LoomSecondaryButton(
                    text = stringResource(Res.string.balance_retry),
                    onClick = onRetry,
                    enabled = !busy,
                )
        }
        if (photo != null && showDraftActions)
            Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                LoomSecondaryButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(Res.string.ui_cancel),
                    onClick = onDiscard,
                    enabled = !busy,
                )
                LoomButton(
                    modifier = Modifier.weight(1f).testTag("save_receipt"),
                    text = stringResource(Res.string.form_save),
                    onClick = onSave,
                    loading = busy,
                )
            }
    }
}

/** The photo or its thumbnail, with what can be done about it. */
@Composable
private fun ReceiptRow(
    photo: ReceiptPhotoUi?,
    preview: ReceiptPhotoUi?,
    previewLoading: Boolean,
    attached: Boolean,
    preparing: Boolean,
    busy: Boolean,
    canManage: Boolean,
    canDelete: Boolean,
    cameraSupported: Boolean,
    onGallery: () -> Unit,
    onCamera: () -> Unit,
    onView: () -> Unit,
    onDiscard: () -> Unit,
    onDelete: () -> Unit,
    onInvalidPhoto: () -> Unit,
) {
    val menu = rememberActionMenuState()
    val hasThumbnail = photo == null && (preview != null || previewLoading)
    Column {
        if (photo != null)
            ReceiptImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DraftPreviewHeight)
                    .padding(LoomSpacing.small),
                photo = photo,
                onInvalidPhoto = onInvalidPhoto,
            )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (hasThumbnail) {
                val thumbnailModifier = Modifier
                    .padding(
                        start = LoomSpacing.content,
                        top = LoomSpacing.small,
                        bottom = LoomSpacing.small,
                    )
                    .size(
                        width = ReceiptThumbnailWidth,
                        height = ReceiptThumbnailHeight,
                    )
                    .clip(MaterialTheme.shapes.small)
                    .clickable(onClick = onView)
                    .testTag("receipt_thumbnail")
                if (preview != null)
                    ReceiptImage(
                        modifier = thumbnailModifier,
                        photo = preview,
                        contentScale = ContentScale.Crop,
                        onInvalidPhoto = onInvalidPhoto,
                    )
                else
                    Box(
                        modifier = thumbnailModifier.shimmer(
                            shouldShimmer = true,
                            shape = MaterialTheme.shapes.small,
                        ),
                    )
            }
            NavigationRow(
                modifier = Modifier.weight(1f).testTag("expense_receipt"),
                title = stringResource(
                    if (attached || photo != null) Res.string.receipt_title
                    else Res.string.receipt_add,
                ),
                description = when {
                    photo != null -> stringResource(Res.string.receipt_ready)
                    attached -> stringResource(Res.string.receipt_view)
                    else -> null
                },
                glyph = if (hasThumbnail) null else Glyph.CAMERA,
                onClick = if (attached && photo == null) onView else menu::show,
                enabled = !busy && (canManage || attached),
                trailingContent = {
                    when {
                        preparing -> ActionProgress()
                        canManage -> ActionMenu(
                            modifier = Modifier.testTag("receipt_options"),
                            state = menu,
                            contentDescription = stringResource(Res.string.receipt_options),
                            items = buildList {
                                add(
                                    ActionMenuItem(
                                        text = TextResource.Resource(
                                            Res.string.receipt_gallery,
                                        ),
                                        onClick = onGallery,
                                        enabled = !busy,
                                    ),
                                )
                                if (cameraSupported)
                                    add(
                                        ActionMenuItem(
                                            text = TextResource.Resource(
                                                Res.string.receipt_camera,
                                            ),
                                            onClick = onCamera,
                                            enabled = !busy,
                                        ),
                                    )
                                when {
                                    photo != null -> add(
                                        ActionMenuItem(
                                            text = TextResource.Resource(
                                                Res.string.receipt_discard,
                                            ),
                                            onClick = onDiscard,
                                            enabled = !busy,
                                        ),
                                    )
                                    canDelete && attached -> add(
                                        ActionMenuItem(
                                            text = TextResource.Resource(
                                                Res.string.receipt_delete,
                                            ),
                                            onClick = onDelete,
                                            enabled = !busy,
                                            destructive = true,
                                        ),
                                    )
                                }
                            },
                        )
                        else -> {
                            LoomIcon(
                                modifier = Modifier.size(18.dp),
                                glyph = Glyph.CHEVRON_RIGHT,
                                decorative = true,
                                tint = MaterialTheme.colorScheme.outline,
                            )
                        }
                    }
                },
            )
        }
    }
}
