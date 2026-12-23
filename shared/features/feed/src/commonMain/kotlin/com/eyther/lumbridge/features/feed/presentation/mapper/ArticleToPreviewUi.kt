package com.eyther.lumbridge.features.feed.presentation.mapper

import com.eyther.lumbridge.features.feed.domain.model.ArticleDomain
import com.eyther.lumbridge.features.feed.presentation.model.ArticlePreviewUi
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime

fun ArticleDomain.toPreviewUi(timeZone: String, today: LocalDate): ArticlePreviewUi {
    val publishedOn = publishedAt.toLocalDateTime(TimeZone.of(timeZone)).date
    return ArticlePreviewUi(
        id = id,
        title = title,
        url = url,
        source = source,
        summary = summary,
        imageUrl = imageUrl,
        publishedOn = publishedOn,
        daysOld = publishedOn.daysUntil(today),
    )
}
