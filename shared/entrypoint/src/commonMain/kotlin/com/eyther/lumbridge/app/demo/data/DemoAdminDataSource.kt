package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.admin.domain.datasource.AdminDataSource
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain
import com.eyther.lumbridge.features.admin.domain.model.HouseholdUsageDomain
import com.eyther.lumbridge.features.admin.domain.model.JobRunDomain
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

/** Sample totals for the preview, with one failing feed so both states can be seen. */
class DemoAdminDataSource : AdminDataSource {

    override suspend fun isAdmin(): AppResult<Boolean> = AppResult.Success(true)

    override suspend fun getStatistics(): AppResult<AdminStatisticsDomain> =
        AppResult.Success(
            AdminStatisticsDomain(
                people = 48,
                newPeople = 6,
                activePeople = 31,
                households = 19,
                newHouseholds = 2,
                householdMembers = 47,
                weeklyHouseholds = listOf(7, 8, 9, 9, 11, 12, 13, 15, 16, 17, 17, 19),
                householdsUsing = HouseholdUsageDomain(
                    shopping = 17,
                    money = 14,
                    tasks = 11,
                ),
            ),
        )

    override suspend fun getHealth(): AppResult<AdminHealthDomain> {
        val now = Clock.System.now()
        return AppResult.Success(
            AdminHealthDomain(
                checkedAt = now,
                householdJob = JobRunDomain(finishedAt = now - 1.minutes, succeeded = true),
                feedJob = JobRunDomain(finishedAt = now - 12.minutes, succeeded = true),
                sentNotifications = 212,
                failedNotifications = 0,
                refusedDevices = 0,
                refusingServices = 0,
                lateNotifications = 0,
                feeds = 41,
                failingFeeds = 3,
                latePhotoDeletions = 0,
                databaseBytes = 118L * 1024 * 1024,
                storageBytes = 640L * 1024 * 1024,
            ),
        )
    }
}
