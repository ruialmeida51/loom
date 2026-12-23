package com.eyther.lumbridge.di.games

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.datasource.GameSaveDataSource
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.quietcolours.data.drawing.DrawnPieceMapDataSource
import com.eyther.lumbridge.games.quietcolours.data.local.LocalPaintingProgressDataSource
import com.eyther.lumbridge.games.quietcolours.data.resources.ResourcePictureDataSource
import com.eyther.lumbridge.games.quietcolours.domain.datasource.PaintingProgressDataSource
import com.eyther.lumbridge.games.quietcolours.domain.datasource.PictureDataSource
import com.eyther.lumbridge.games.quietcolours.domain.datasource.PieceMapDataSource
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetGalleryStreamUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetNextPictureUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPaintingUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPaintingsStreamUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPatternPageUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPatternUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPictureUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.SavePaintingUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.SavePatternPageUseCase
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.GalleryScreenViewModel
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.PaintingScreenViewModel
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.PatternsScreenViewModel
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.GalleryScreenViewModelContract
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PaintingScreenViewModelContract
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PatternsScreenViewModelContract
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class QuietColoursModule {
    @Single
    fun providePictureDataSource(): PictureDataSource =
        ResourcePictureDataSource()

    @Single
    fun providePieceMapDataSource(): PieceMapDataSource =
        DrawnPieceMapDataSource()

    @Single
    fun providePaintingProgressDataSource(
        gameSaveDataSource: GameSaveDataSource,
    ): PaintingProgressDataSource =
        LocalPaintingProgressDataSource(
            gameSaveDataSource = gameSaveDataSource,
        )

    @Single
    fun provideGetPictureUseCase(
        pictureDataSource: PictureDataSource,
        getPatternUseCase: GetPatternUseCase,
    ): GetPictureUseCase =
        GetPictureUseCase(
            pictureDataSource = pictureDataSource,
            getPatternUseCase = getPatternUseCase,
        )

    @Single
    fun provideGetPatternUseCase(): GetPatternUseCase =
        GetPatternUseCase()

    @Single
    fun provideGetPaintingUseCase(
        getPictureUseCase: GetPictureUseCase,
        pieceMapDataSource: PieceMapDataSource,
        paintingProgressDataSource: PaintingProgressDataSource,
    ): GetPaintingUseCase =
        GetPaintingUseCase(
            getPictureUseCase = getPictureUseCase,
            pieceMapDataSource = pieceMapDataSource,
            paintingProgressDataSource = paintingProgressDataSource,
        )

    @Single
    fun provideGetPaintingsStreamUseCase(
        pieceMapDataSource: PieceMapDataSource,
        paintingProgressDataSource: PaintingProgressDataSource,
    ): GetPaintingsStreamUseCase =
        GetPaintingsStreamUseCase(
            pieceMapDataSource = pieceMapDataSource,
            paintingProgressDataSource = paintingProgressDataSource,
        )

    @Single
    fun provideGetGalleryStreamUseCase(
        pictureDataSource: PictureDataSource,
        paintingProgressDataSource: PaintingProgressDataSource,
        getPaintingsStreamUseCase: GetPaintingsStreamUseCase,
    ): GetGalleryStreamUseCase =
        GetGalleryStreamUseCase(
            pictureDataSource = pictureDataSource,
            paintingProgressDataSource = paintingProgressDataSource,
            getPaintingsStreamUseCase = getPaintingsStreamUseCase,
        )

    @Single
    fun provideGetNextPictureUseCase(
        pictureDataSource: PictureDataSource,
        getPaintingUseCase: GetPaintingUseCase,
    ): GetNextPictureUseCase =
        GetNextPictureUseCase(
            pictureDataSource = pictureDataSource,
            getPaintingUseCase = getPaintingUseCase,
        )

    @Single
    fun provideSavePaintingUseCase(
        paintingProgressDataSource: PaintingProgressDataSource,
    ): SavePaintingUseCase =
        SavePaintingUseCase(
            paintingProgressDataSource = paintingProgressDataSource,
        )

    @Single
    fun provideGetPatternPageUseCase(
        paintingProgressDataSource: PaintingProgressDataSource,
    ): GetPatternPageUseCase =
        GetPatternPageUseCase(
            paintingProgressDataSource = paintingProgressDataSource,
        )

    @Single
    fun provideSavePatternPageUseCase(
        paintingProgressDataSource: PaintingProgressDataSource,
    ): SavePatternPageUseCase =
        SavePatternPageUseCase(
            paintingProgressDataSource = paintingProgressDataSource,
        )

    @KoinViewModel(binds = [GalleryScreenViewModelContract::class])
    fun provideGalleryScreenViewModel(
        getGalleryStreamUseCase: GetGalleryStreamUseCase,
        getPaintingUseCase: GetPaintingUseCase,
        keepBestUseCase: KeepBestUseCase,
    ): GalleryScreenViewModelContract =
        GalleryScreenViewModel(
            getGalleryStreamUseCase = getGalleryStreamUseCase,
            getPaintingUseCase = getPaintingUseCase,
            keepBestUseCase = keepBestUseCase,
        )

    @KoinViewModel(binds = [PatternsScreenViewModelContract::class])
    fun providePatternsScreenViewModel(
        getPatternUseCase: GetPatternUseCase,
        getPaintingsStreamUseCase: GetPaintingsStreamUseCase,
        getPatternPageUseCase: GetPatternPageUseCase,
        savePatternPageUseCase: SavePatternPageUseCase,
        logManager: LogManager,
    ): PatternsScreenViewModelContract =
        PatternsScreenViewModel(
            getPatternUseCase = getPatternUseCase,
            getPaintingsStreamUseCase = getPaintingsStreamUseCase,
            getPatternPageUseCase = getPatternPageUseCase,
            savePatternPageUseCase = savePatternPageUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [PaintingScreenViewModelContract::class])
    fun providePaintingScreenViewModel(
        @InjectedParam params: PaintingScreenViewModelContract.Params,
        getPaintingUseCase: GetPaintingUseCase,
        savePaintingUseCase: SavePaintingUseCase,
        getNextPictureUseCase: GetNextPictureUseCase,
        logManager: LogManager,
    ): PaintingScreenViewModelContract =
        PaintingScreenViewModel(
            params = params,
            getPaintingUseCase = getPaintingUseCase,
            savePaintingUseCase = savePaintingUseCase,
            getNextPictureUseCase = getNextPictureUseCase,
            logManager = logManager,
        )
}
