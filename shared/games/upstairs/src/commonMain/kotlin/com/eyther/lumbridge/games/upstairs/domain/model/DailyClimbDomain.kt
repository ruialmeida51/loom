package com.eyther.lumbridge.games.upstairs.domain.model

import kotlinx.datetime.LocalDate

/** The best climb of one [day], when everyone gets the same stairs. */
data class DailyClimbDomain(val day: LocalDate, val stairs: Int)
