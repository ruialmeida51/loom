package com.eyther.lumbridge.features.admin.domain.model

import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * Whether Loom's own machinery is keeping up. Totals only, like [AdminStatisticsDomain].
 *
 * @param householdJob Null when the job has never reported a run.
 * @param feedJob Null when the job has never reported a run.
 * @param lateNotifications Waiting for longer than fifteen minutes.
 * @param latePhotoDeletions Waiting for longer than an hour.
 */
data class AdminHealthDomain(
    val checkedAt: Instant,
    val householdJob: JobRunDomain?,
    val feedJob: JobRunDomain?,
    val sentNotifications: Long,
    val failedNotifications: Long,
    val lateNotifications: Long,
    val feeds: Long,
    val failingFeeds: Long,
    val latePhotoDeletions: Long,
    val databaseBytes: Long,
    val storageBytes: Long,
) {
    val householdJobHealthy: Boolean = householdJob.isHealthy(checkedAt, 15.minutes)
    val feedJobHealthy: Boolean = feedJob.isHealthy(checkedAt, 2.hours)
    val notificationsHealthy: Boolean = failedNotifications == 0L && lateNotifications == 0L
    val feedsHealthy: Boolean = feedJobHealthy && failingFeeds == 0L
    val photosHealthy: Boolean = latePhotoDeletions == 0L
    val databasePercent: Int = databaseBytes.percentOf(FREE_DATABASE_BYTES)
    val storagePercent: Int = storageBytes.percentOf(FREE_STORAGE_BYTES)

    val attentionCount: Int = listOf(
        householdJobHealthy,
        notificationsHealthy,
        feedsHealthy,
        photosHealthy,
        databasePercent < NEARLY_FULL_PERCENT,
        storagePercent < NEARLY_FULL_PERCENT,
    )
        .count { healthy -> !healthy }

    companion object {
        // What Supabase's free plan includes.
        const val FREE_DATABASE_BYTES = 500L * 1024 * 1024
        const val FREE_STORAGE_BYTES = 1024L * 1024 * 1024
        const val NEARLY_FULL_PERCENT = 80
    }
}
