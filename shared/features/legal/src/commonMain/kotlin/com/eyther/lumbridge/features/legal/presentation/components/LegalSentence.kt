package com.eyther.lumbridge.features.legal.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.eyther.lumbridge.features.legal.domain.model.LegalDocumentDomain
import com.eyther.lumbridge.features.legal.generated.resources.Res
import com.eyther.lumbridge.features.legal.generated.resources.privacy_policy
import com.eyther.lumbridge.features.legal.generated.resources.terms_of_use
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * A sentence that names the terms and the privacy policy, with both names opening their document.
 * [sentence] takes the terms' name first and the policy's second.
 */
@Composable
fun LegalSentence(
    sentence: StringResource,
    onOpenDocument: (document: LegalDocumentDomain) -> Unit,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    textAlign: TextAlign = TextAlign.Start,
) {
    val terms = stringResource(Res.string.terms_of_use)
    val policy = stringResource(Res.string.privacy_policy)
    val text = stringResource(sentence, terms, policy)
    val documents = listOf(
        terms to LegalDocumentDomain.TERMS,
        policy to LegalDocumentDomain.PRIVACY_POLICY,
    )
    val linkStyles = TextLinkStyles(
        style = SpanStyle(
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
        ),
    )
    Text(
        modifier = modifier,
        text = buildAnnotatedString {
            append(text)
            documents.forEach { (name, document) ->
                val start = text.indexOf(name)
                addLink(
                    clickable = LinkAnnotation.Clickable(
                        tag = document.name,
                        styles = linkStyles,
                        linkInteractionListener = { onOpenDocument(document) },
                    ),
                    start = start,
                    end = start + name.length,
                )
            }
        },
        style = style,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign,
    )
}
