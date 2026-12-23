package com.eyther.lumbridge.features.expenses.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.form_save
import com.eyther.lumbridge.features.expenses.generated.resources.form_save_amount
import org.jetbrains.compose.resources.stringResource

/** Save, naming the amount it is about to record once there is one. */
@Composable
internal fun saveText(amount: String?): String =
    if (amount == null) {
        stringResource(Res.string.form_save)
    } else {
        stringResource(Res.string.form_save_amount, amount)
    }
