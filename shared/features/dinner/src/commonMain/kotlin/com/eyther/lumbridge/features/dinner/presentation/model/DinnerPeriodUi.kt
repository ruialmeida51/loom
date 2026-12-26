package com.eyther.lumbridge.features.dinner.presentation.model

/** Which days a page shows. Weeks here are seven days counted from today, not Monday to Sunday. */
enum class DinnerPeriodUi {
    // Tonight and the six days after it.
    NEXT,
    EARLIER,
    LATER,
}
