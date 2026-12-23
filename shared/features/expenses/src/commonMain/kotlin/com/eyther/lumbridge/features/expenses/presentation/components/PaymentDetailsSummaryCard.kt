package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.presentation.model.PaymentDetailsUi

@Composable
internal fun PaymentDetailsSummaryCard(details: PaymentDetailsUi) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.tone(LoomTone.MINT).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(LoomSpacing.content),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            PaymentPeople(from = details.from, to = details.to)
            Text(
                text = paymentTitle(
                    fromName = details.from.name,
                    toName = details.to.name,
                    isUserSender = details.isUserSender,
                    isUserRecipient = details.isUserRecipient,
                ),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(text = details.amount, style = MaterialTheme.typography.displayMedium)
        }
    }
}
