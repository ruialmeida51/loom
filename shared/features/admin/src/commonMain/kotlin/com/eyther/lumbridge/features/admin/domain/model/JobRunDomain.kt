package com.eyther.lumbridge.features.admin.domain.model

import kotlin.time.Duration
import kotlin.time.Instant

/** The last time a scheduled job finished, and whether it went well. */
data class JobRunDomain(val finishedAt: Instant, val succeeded: Boolean)

/** Whether the job ran well within [maximumAge]. One that never ran is not healthy. */
internal fun JobRunDomain?.isHealthy(now: Instant, maximumAge: Duration): Boolean =
    this != null && succeeded && now - finishedAt <= maximumAge
