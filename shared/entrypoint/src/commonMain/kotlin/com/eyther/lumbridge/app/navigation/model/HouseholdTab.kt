package com.eyther.lumbridge.app.navigation.model

import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.tab_house
import com.eyther.lumbridge.shared.entrypoint.generated.resources.tab_money
import com.eyther.lumbridge.shared.entrypoint.generated.resources.tab_plan
import com.eyther.lumbridge.shared.entrypoint.generated.resources.token_home
import com.eyther.lumbridge.shared.entrypoint.generated.resources.ui_shopping
import org.jetbrains.compose.resources.StringResource

/**
 * The tab bar, in the order it shows. Plan, Money and House open the Tasks, Balances and More
 * destinations: saved state and links use those names, so they must stay.
 */
internal enum class HouseholdTab(
    val destination: HouseholdDestination,
    val label: StringResource,
    val glyph: Glyph,
) {
    HOME(
        destination = HouseholdDestination.Home,
        label = Res.string.token_home,
        glyph = Glyph.HOME,
    ),
    SHOPPING(
        destination = HouseholdDestination.Shopping,
        label = Res.string.ui_shopping,
        glyph = Glyph.SHOPPING,
    ),
    PLAN(
        destination = HouseholdDestination.Tasks,
        label = Res.string.tab_plan,
        glyph = Glyph.CALENDAR,
    ),
    MONEY(
        destination = HouseholdDestination.Balances,
        label = Res.string.tab_money,
        glyph = Glyph.MONEY,
    ),
    HOUSE(
        destination = HouseholdDestination.More,
        label = Res.string.tab_house,
        glyph = Glyph.HOUSEHOLD,
    ),
}
