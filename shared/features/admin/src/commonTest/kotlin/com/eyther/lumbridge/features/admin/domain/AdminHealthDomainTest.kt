package com.eyther.lumbridge.features.admin.domain

import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.JobRunDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class AdminHealthDomainTest {
    private val now = Instant.fromEpochSeconds(1_800_000_000)
    private val healthy = AdminHealthDomain(
        checkedAt = now,
        householdJob = JobRunDomain(finishedAt = now - 1.minutes, succeeded = true),
        feedJob = JobRunDomain(finishedAt = now - 30.minutes, succeeded = true),
        sentNotifications = 10,
        failedNotifications = 0,
        refusedDevices = 1,
        refusingServices = 0,
        lateNotifications = 0,
        feeds = 4,
        failingFeeds = 0,
        latePhotoDeletions = 0,
        databaseBytes = 1,
        storageBytes = 1,
    )

    @Test
    fun nothingNeedsALookWhenEverythingIsOnTime() {
        assertEquals(0, healthy.attentionCount)
    }

    @Test
    fun aJobThatStoppedFailedOrNeverRanNeedsALook() {
        val stopped = healthy.copy(
            householdJob = JobRunDomain(finishedAt = now - 1.hours, succeeded = true),
        )
        val failed = healthy.copy(feedJob = JobRunDomain(finishedAt = now, succeeded = false))
        val neverRan = healthy.copy(householdJob = null)

        assertFalse(stopped.householdJobHealthy)
        assertFalse(failed.feedsHealthy)
        assertFalse(neverRan.householdJobHealthy)
        assertEquals(1, neverRan.attentionCount)
    }

    @Test
    fun aNearlyFullFreePlanNeedsALook() {
        val full = healthy.copy(storageBytes = AdminHealthDomain.FREE_STORAGE_BYTES * 2)

        assertEquals(100, full.storagePercent)
        assertEquals(1, full.attentionCount)
        assertTrue(full.photosHealthy)
    }

    @Test
    fun aServiceTurningPhonesAwayNeedsALook() {
        assertTrue(healthy.notificationsHealthy, "Someone deleted the app")
        val refused = healthy.copy(refusedDevices = 4, refusingServices = 1)
        assertFalse(refused.notificationsHealthy)
        assertEquals(1, refused.attentionCount)
    }
}
