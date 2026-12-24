package com.eyther.lumbridge.games.upstairs.domain.model

/** @param climb the one to carry on with, exactly as it was. */
data class StairsSaveDomain(
    val record: StairsRecordDomain = StairsRecordDomain(),
    val climb: ClimbDomain? = null,
)
