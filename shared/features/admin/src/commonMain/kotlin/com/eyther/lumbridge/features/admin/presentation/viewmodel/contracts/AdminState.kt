package com.eyther.lumbridge.features.admin.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain
import com.eyther.lumbridge.features.admin.presentation.model.AdminTabUi

data class AdminState(
    val tab: AdminTabUi = AdminTabUi.NUMBERS,
    val statistics: AdminStatisticsDomain? = null,
    val health: AdminHealthDomain? = null,
    val refreshing: Boolean = false,
    val loadError: TextResource? = null,
) {
    val loading: Boolean = loadError == null && (statistics == null || health == null)
}
