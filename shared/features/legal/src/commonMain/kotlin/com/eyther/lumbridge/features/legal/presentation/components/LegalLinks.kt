package com.eyther.lumbridge.features.legal.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.DestructiveButton
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.features.legal.domain.model.LegalDocumentDomain
import com.eyther.lumbridge.features.legal.generated.resources.Res
import com.eyther.lumbridge.features.legal.generated.resources.delete_account
import org.jetbrains.compose.resources.stringResource

@Composable
fun LegalLinks(
    onOpenDocument: (document: LegalDocumentDomain) -> Unit,
    showAccountDeletion: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GroupedSurface { LegalRows(onOpenDocument = onOpenDocument) }
        if (showAccountDeletion) {
            DestructiveButton(
                text = stringResource(Res.string.delete_account),
                onClick = { onOpenDocument(LegalDocumentDomain.ACCOUNT_DELETION) },
            )
        }
    }
}
