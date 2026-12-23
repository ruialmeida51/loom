package com.eyther.lumbridge.games.nestguard.domain.model

/** The endless stairs. [floor] waits for you while you are away. */
data class ClimbDomain(
    val floor: Int = 1,
    val best: Int = 0,
    val climbing: Boolean = false,
    val helpers: List<HelperDomain> = emptyList(),
)
