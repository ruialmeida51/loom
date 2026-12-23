package com.eyther.lumbridge.features.admin.data.network.mapper

import com.eyther.lumbridge.features.admin.data.network.model.response.AdminHealthResponse
import com.eyther.lumbridge.features.admin.data.network.model.response.AdminStatisticsResponse
import com.eyther.lumbridge.features.admin.data.network.model.response.HouseholdUsageResponse
import com.eyther.lumbridge.features.admin.data.network.model.response.JobRunResponse
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain
import com.eyther.lumbridge.features.admin.domain.model.HouseholdUsageDomain
import com.eyther.lumbridge.features.admin.domain.model.JobRunDomain
import kotlin.time.Instant

internal fun AdminStatisticsResponse.toDomain(): AdminStatisticsDomain =
    AdminStatisticsDomain(
        people = people,
        newPeople = newPeople,
        activePeople = activePeople,
        households = households,
        newHouseholds = newHouseholds,
        householdMembers = householdMembers,
        weeklyHouseholds = weeklyHouseholds,
        householdsUsing = householdsUsing.toDomain(),
    )

private fun HouseholdUsageResponse.toDomain(): HouseholdUsageDomain =
    HouseholdUsageDomain(shopping = shopping, money = money, tasks = tasks)

internal fun AdminHealthResponse.toDomain(): AdminHealthDomain =
    AdminHealthDomain(
        checkedAt = Instant.parse(checkedAt),
        householdJob = householdJob?.toDomain(),
        feedJob = feedJob?.toDomain(),
        sentNotifications = notifications.sent,
        failedNotifications = notifications.failed,
        lateNotifications = notifications.late,
        refusedDevices = refusedDevices,
        refusingServices = refusingServices,
        feeds = feeds.total,
        failingFeeds = feeds.failing,
        latePhotoDeletions = latePhotoDeletions,
        databaseBytes = databaseBytes,
        storageBytes = storageBytes,
    )

private fun JobRunResponse.toDomain(): JobRunDomain =
    JobRunDomain(finishedAt = Instant.parse(finishedAt), succeeded = succeeded)
