package com.eyther.lumbridge.features.authentication.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.authentication.domain.model.VerificationCodeDomain
import com.eyther.lumbridge.features.authentication.generated.resources.Res
import com.eyther.lumbridge.features.authentication.generated.resources.verification_code_label
import org.jetbrains.compose.resources.stringResource

private val BoxHeight = 56.dp

/**
 * One box for each digit of the emailed code. It is a single field underneath, so pasting and the
 * phone's own suggestion of the code fill every box at once.
 */
@Composable
internal fun VerificationCodeInput(
    code: String,
    onCodeChanged: (code: String) -> Unit,
    enabled: Boolean,
    onSubmit: () -> Unit,
) {
    val label = stringResource(Res.string.verification_code_label)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    // Checking a code disables the field, which drops its focus; a refused one asks for another.
    LaunchedEffect(enabled) { if (enabled) focusRequester.requestFocus() }
    BasicTextField(
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .testTag("verification_code")
            .semantics { contentType = ContentType.SmsOtpCode },
        value = code,
        onValueChange = onCodeChanged,
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            Box {
                Row(
                    modifier = Modifier.clearAndSetSemantics { text = AnnotatedString(label) },
                    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
                ) {
                    repeat(VerificationCodeDomain.LENGTH) { index ->
                        DigitBox(
                            modifier = Modifier.weight(1f),
                            digit = code.getOrNull(index),
                            isNext = isFocused && index == code.length,
                        )
                    }
                }
                // The boxes show the digits; the field's own text only has to be there.
                Box(modifier = Modifier.matchParentSize().alpha(0f)) { innerTextField() }
            }
        },
    )
}

@Composable
private fun DigitBox(digit: Char?, isNext: Boolean, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(BoxHeight),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = if (isNext) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit?.toString().orEmpty(),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
    }
}
