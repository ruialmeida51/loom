package com.eyther.lumbridge.games.quietcolours.domain.datasource

import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingProgressDomain
import kotlinx.coroutines.flow.Flow

/** What someone has coloured, kept on their phone. */
interface PaintingProgressDataSource {
    /** The progress of each of [pictureIds], again after every change. */
    fun streamProgress(pictureIds: List<String>): Flow<Map<String, PaintingProgressDomain>>

    suspend fun getProgress(pictureId: String): PaintingProgressDomain

    suspend fun saveProgress(pictureId: String, progress: PaintingProgressDomain)

    /** The picture last worked on, or null before the first. */
    suspend fun getLastPictureId(): String?

    suspend fun saveLastPictureId(pictureId: String)

    suspend fun getPatternPage(): Int

    suspend fun savePatternPage(page: Int)
}
