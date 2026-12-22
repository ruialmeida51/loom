package com.eyther.lumbridge.features.shopping.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain

/** A list as the lists sheet shows it, archived ones included. */
@Immutable
data class ShoppingManagedListUi(
    val list: ShoppingListDomain,
    val toBuyCount: Int,
    val selected: Boolean,
)
