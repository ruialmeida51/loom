package com.eyther.lumbridge.features.authentication.presentation.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.features.authentication.generated.resources.Res
import com.eyther.lumbridge.features.authentication.generated.resources.ui_email
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EmailInput(value: String, onValueChanged: (value: String) -> Unit, enabled: Boolean) {
    LabelledTextField(
        modifier = Modifier
            .testTag("auth_email")
            .semantics { contentType = ContentType.EmailAddress },
        value = value,
        onValueChange = onValueChanged,
        label = stringResource(Res.string.ui_email),
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Next,
        ),
    )
}
