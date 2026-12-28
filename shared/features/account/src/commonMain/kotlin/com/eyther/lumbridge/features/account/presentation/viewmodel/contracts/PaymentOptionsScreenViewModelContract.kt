package com.eyther.lumbridge.features.account.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import kotlinx.coroutines.flow.StateFlow

abstract class PaymentOptionsScreenViewModelContract : LoomViewModel() {
    data class Params(val userId: String)

    abstract val state: StateFlow<PaymentOptionsState>

    abstract fun onRefresh()

    abstract fun onAdd()

    abstract fun onEdit(option: PaymentOptionDomain)

    abstract fun onKindChanged(kind: PaymentOptionKindDomain)

    abstract fun onValueChanged(value: String)

    abstract fun onNameChanged(value: String)

    abstract fun onSave()

    abstract fun onCloseForm()

    /** [ids] is every option, the favourite first. */
    abstract fun onReorder(ids: List<String>)

    abstract fun onDelete()

    abstract fun onConfirmDelete()

    abstract fun onDismissDelete()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
