package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climb.canPay
import com.eyther.lumbridge.games.upstairs.domain.climb.lessonPrice
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.practise
import com.eyther.lumbridge.games.upstairs.generated.resources.practise_does
import com.eyther.lumbridge.games.upstairs.presentation.board.LESSON_PICTURE
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/** Practising a kind of hand makes it worth more for the whole climb. */
@Composable
internal fun LessonSheet(
    climb: ClimbDomain,
    kind: HandKindDomain,
    sprites: PixelSheet,
    onPractise: (kind: HandKindDomain) -> Unit,
    onClose: () -> Unit,
) = HouseSheet(
    title = stringResource(Res.string.practise, stringResource(kind.nameText)),
    onClose = onClose,
    picture = {
        TilePicture(
            modifier = Modifier.width(SheetPicture),
            name = LESSON_PICTURE,
            sprites = sprites,
        )
    },
    buttons = {
        BuyButton(
            price = climb.lessonPrice,
            affordable = climb.canPay(climb.lessonPrice),
            refusal = null,
            onBuy = {
                onClose()
                onPractise(kind)
            },
        )
    },
) { LessonWords(climb = climb, kind = kind, sprites = sprites) }

@Composable
internal fun LessonWords(climb: ClimbDomain, kind: HandKindDomain, sprites: PixelSheet) {
    val lesson = StairsTuning.lesson(kind)
    SheetText(
        stringResource(
            Res.string.practise_does,
            climb.level(kind) + 1,
            lesson.points,
            lesson.multiplier,
        ),
    )
    ExampleHand(kind = kind, sprites = sprites)
}
