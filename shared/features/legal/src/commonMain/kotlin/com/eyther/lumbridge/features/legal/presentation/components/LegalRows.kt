package com.eyther.lumbridge.features.legal.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.features.legal.domain.model.LegalDocumentDomain
import com.eyther.lumbridge.features.legal.generated.resources.Res
import com.eyther.lumbridge.features.legal.generated.resources.privacy_policy
import com.eyther.lumbridge.features.legal.generated.resources.terms_of_use
import org.jetbrains.compose.resources.stringResource

/** The privacy policy and the terms, as two rows inside a grouped card. */
@Composable
fun LegalRows(onOpenDocument: (document: LegalDocumentDomain) -> Unit) {
    NavigationRow(
        title = stringResource(Res.string.privacy_policy),
        glyph = Glyph.DOCUMENT,
        onClick = { onOpenDocument(LegalDocumentDomain.PRIVACY_POLICY) },
    )
    LoomDivider()
    NavigationRow(
        title = stringResource(Res.string.terms_of_use),
        glyph = Glyph.DOCUMENT,
        onClick = { onOpenDocument(LegalDocumentDomain.TERMS) },
    )
}
