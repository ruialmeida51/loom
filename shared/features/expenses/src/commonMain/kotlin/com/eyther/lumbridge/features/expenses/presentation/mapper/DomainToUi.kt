package com.eyther.lumbridge.features.expenses.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.token_bills
import com.eyther.lumbridge.features.expenses.generated.resources.token_food_drink
import com.eyther.lumbridge.features.expenses.generated.resources.token_gifts
import com.eyther.lumbridge.features.expenses.generated.resources.token_groceries
import com.eyther.lumbridge.features.expenses.generated.resources.token_health
import com.eyther.lumbridge.features.expenses.generated.resources.token_home
import com.eyther.lumbridge.features.expenses.generated.resources.token_other
import com.eyther.lumbridge.features.expenses.generated.resources.token_pets
import com.eyther.lumbridge.features.expenses.generated.resources.token_travel
import org.jetbrains.compose.resources.stringResource

/**
 * The category's name in the app's language. Public so Insights labels its breakdown the same way.
 */
@Composable
fun ExpenseCategoryDomain.label(): String =
    stringResource(
        when (this) {
            ExpenseCategoryDomain.GROCERIES -> Res.string.token_groceries
            ExpenseCategoryDomain.FOOD_DRINK -> Res.string.token_food_drink
            ExpenseCategoryDomain.BILLS -> Res.string.token_bills
            ExpenseCategoryDomain.HOME -> Res.string.token_home
            ExpenseCategoryDomain.TRAVEL -> Res.string.token_travel
            ExpenseCategoryDomain.HEALTH -> Res.string.token_health
            ExpenseCategoryDomain.PETS -> Res.string.token_pets
            ExpenseCategoryDomain.GIFTS -> Res.string.token_gifts
            ExpenseCategoryDomain.OTHER -> Res.string.token_other
        },
    )
