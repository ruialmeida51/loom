package com.eyther.lumbridge.games.upstairs.domain.counting

import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber

/** What a hand comes to. @param multiplier in hundredths. */
internal fun worth(points: WholeNumber, multiplier: WholeNumber): WholeNumber =
    points * multiplier / WHOLE
