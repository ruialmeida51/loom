package com.eyther.lumbridge.features.admin.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.JobRunDomain
import com.eyther.lumbridge.features.admin.generated.resources.Res
import com.eyther.lumbridge.features.admin.generated.resources.admin_devices_refused
import com.eyther.lumbridge.features.admin.generated.resources.admin_feeds_failing
import com.eyther.lumbridge.features.admin.generated.resources.admin_feeds_well
import com.eyther.lumbridge.features.admin.generated.resources.admin_last_run_failed
import com.eyther.lumbridge.features.admin.generated.resources.admin_megabytes
import com.eyther.lumbridge.features.admin.generated.resources.admin_never_ran
import com.eyther.lumbridge.features.admin.generated.resources.admin_notifications_late
import com.eyther.lumbridge.features.admin.generated.resources.admin_notifications_sent
import com.eyther.lumbridge.features.admin.generated.resources.admin_photos_late
import com.eyther.lumbridge.features.admin.generated.resources.admin_photos_well
import com.eyther.lumbridge.features.admin.generated.resources.admin_ran_hours
import com.eyther.lumbridge.features.admin.generated.resources.admin_ran_minutes
import com.eyther.lumbridge.features.admin.generated.resources.admin_ran_now
import kotlin.time.Instant
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val MEGABYTE = 1024L * 1024

/** When a job last ran, as the largest unit that fits. */
@Composable
internal fun JobRunDomain?.lastRunText(now: Instant): String {
    if (this == null) return stringResource(Res.string.admin_never_ran)

    val age = now - finishedAt
    val minutes = age.inWholeMinutes.toInt()
    val hours = age.inWholeHours.toInt()
    return when {
        !succeeded -> stringResource(Res.string.admin_last_run_failed)
        minutes < 1 -> stringResource(Res.string.admin_ran_now)
        hours < 1 -> pluralStringResource(Res.plurals.admin_ran_minutes, minutes, minutes)
        else -> pluralStringResource(Res.plurals.admin_ran_hours, hours, hours)
    }
}

@Composable
internal fun AdminHealthDomain.notificationsText(): String =
    when {
        devicesMostlyRefused ->
            stringResource(Res.string.admin_devices_refused, refusedDevices, sentNotifications)
        lateNotifications > 0 ->
            stringResource(
                Res.string.admin_notifications_late,
                lateNotifications,
                failedNotifications,
            )
        else ->
            stringResource(
                Res.string.admin_notifications_sent,
                sentNotifications,
                failedNotifications,
            )
    }

@Composable
internal fun AdminHealthDomain.feedsText(): String =
    when {
        !feedJobHealthy -> feedJob.lastRunText(now = checkedAt)
        failingFeeds > 0 -> stringResource(Res.string.admin_feeds_failing, failingFeeds, feeds)
        else -> stringResource(Res.string.admin_feeds_well, feeds)
    }

@Composable
internal fun AdminHealthDomain.photosText(): String =
    if (latePhotoDeletions > 0) stringResource(Res.string.admin_photos_late, latePhotoDeletions)
    else stringResource(Res.string.admin_photos_well)

/** A size against its limit, in megabytes. */
@Composable
internal fun sizeText(bytes: Long, limit: Long): String =
    stringResource(Res.string.admin_megabytes, bytes / MEGABYTE, limit / MEGABYTE)
