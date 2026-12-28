package com.eyther.lumbridge.features.account.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.generated.resources.Res
import com.eyther.lumbridge.features.account.generated.resources.payment_option_delete
import com.eyther.lumbridge.features.account.generated.resources.payment_option_delete_message
import com.eyther.lumbridge.features.account.generated.resources.payment_option_delete_title
import com.eyther.lumbridge.features.account.generated.resources.payment_option_keep
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * @param options The favourite first. Null until they have loaded: saving writes all of them, so
 * nothing can be added or moved before.
 * @param form The one being written, as typed.
 */
data class PaymentOptionsState(
    val options: ImmutableList<PaymentOptionDomain>? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val busy: Boolean = false,
    val form: PaymentOptionDomain? = null,
    val deleting: PaymentOptionDomain? = null,
    val loadError: TextResource? = null,
    val orderError: TextResource? = null,
    val formError: TextResource? = null,
    val deleteError: TextResource? = null,
    val feedback: TextResource? = null,
) {
    val shown: ImmutableList<PaymentOptionDomain> = options ?: persistentListOf()
    val isNew: Boolean = form != null && shown.none { it.id == form.id }
    val canAdd: Boolean = options != null && options.size < PaymentHandlesDomain.MAX_OPTIONS
    val canSave: Boolean = form != null && form.value.isNotBlank() && !busy
    val deleteConfirmation: DestructiveConfirmationUi? = if (deleting != null) {
        DestructiveConfirmationUi(
            title = TextResource.Resource(Res.string.payment_option_delete_title),
            message = TextResource.Resource(
                Res.string.payment_option_delete_message,
                args = listOf(deleting.name ?: deleting.formatted()),
            ),
            confirmText = TextResource.Resource(Res.string.payment_option_delete),
            cancelText = TextResource.Resource(Res.string.payment_option_keep),
        )
    } else {
        null
    }
}
