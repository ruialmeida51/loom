package com.eyther.lumbridge.features.dinner.testutil

import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain

internal val TestHousehold = HouseholdContextDomain(
    id = "home",
    userId = "you",
    name = "Home",
    currency = "EUR",
    timeZone = "Europe/Lisbon",
)
