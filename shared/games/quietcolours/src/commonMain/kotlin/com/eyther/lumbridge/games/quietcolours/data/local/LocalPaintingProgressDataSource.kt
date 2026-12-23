package com.eyther.lumbridge.games.quietcolours.data.local

import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.quietcolours.domain.datasource.PaintingProgressDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingProgressDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class LocalPaintingProgressDataSource(
    private val gameSaveDataSource: GameSaveDataSource,
) : PaintingProgressDataSource {

    private val changes = MutableStateFlow(0)

    override fun streamProgress(
        pictureIds: List<String>,
    ): Flow<Map<String, PaintingProgressDomain>> =
        changes.map { pictureIds.associateWith { getProgress(pictureId = it) } }

    override suspend fun getProgress(pictureId: String): PaintingProgressDomain {
        val saved = gameSaveDataSource.load(paintedKey(pictureId)).orEmpty()
        return PaintingProgressDomain(painted = saved.split(",").mapNotNull(String::toIntOrNull))
    }

    override suspend fun saveProgress(pictureId: String, progress: PaintingProgressDomain) {
        gameSaveDataSource.save(
            key = paintedKey(pictureId),
            value = progress.painted.ifEmpty { null }?.joinToString(","),
        )
        changes.update { oldState -> oldState + 1 }
    }

    override suspend fun getLastPictureId(): String? = gameSaveDataSource.load(LAST_PICTURE)

    override suspend fun saveLastPictureId(pictureId: String) =
        gameSaveDataSource.save(key = LAST_PICTURE, value = pictureId)

    override suspend fun getPatternPage(): Int =
        gameSaveDataSource.load(PATTERN_PAGE)?.toIntOrNull() ?: 0

    override suspend fun savePatternPage(page: Int) =
        gameSaveDataSource.save(key = PATTERN_PAGE, value = page.toString())

    private fun paintedKey(pictureId: String): String = "$PREFIX.painted.$pictureId"

    private companion object {
        const val PREFIX = "quiet-colours"
        const val LAST_PICTURE = "$PREFIX.last"
        const val PATTERN_PAGE = "$PREFIX.page"
    }
}
