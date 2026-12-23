package com.eyther.lumbridge.games.upstairs.domain.model

/** @param climb the one to carry on with, as it was at its last door. */
data class StairsSaveDomain(
    val record: StairsRecordDomain = StairsRecordDomain(),
    val climb: ClimbDomain? = null,
)
