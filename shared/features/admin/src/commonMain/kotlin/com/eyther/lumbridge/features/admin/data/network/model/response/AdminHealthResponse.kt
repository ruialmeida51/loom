package com.eyther.lumbridge.features.admin.data.network.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AdminHealthResponse(
    @SerialName("checked_at") val checkedAt: String,
    @SerialName("household_job") val householdJob: JobRunResponse?,
    @SerialName("feed_job") val feedJob: JobRunResponse?,
    @SerialName("notifications") val notifications: NotificationHealthResponse,
    @SerialName("refused_devices") val refusedDevices: Long,
    @SerialName("refusing_services") val refusingServices: Long,
    @SerialName("feeds") val feeds: FeedHealthResponse,
    @SerialName("late_photo_deletions") val latePhotoDeletions: Long,
    @SerialName("database_bytes") val databaseBytes: Long,
    @SerialName("storage_bytes") val storageBytes: Long,
)
