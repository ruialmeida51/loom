package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climb.canPay
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.practise
import com.eyther.lumbridge.games.upstairs.generated.resources.practise_does
import com.eyther.lumbridge.games.upstairs.presentation.board.LessonPicture
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/** Practising a kind of hand makes it worth more for the whole climb. */
@Composable
internal fun LessonSheet(
    climb: ClimbDomain,
    kind: HandKindDomain,
    sprites: SpriteSheet,
    onPractise: (kind: HandKindDomain) -> Unit,
    onClose: () -> Unit,
) {
    val lesson = StairsTuning.lesson(kind)
    HouseSheet(
        title = stringResource(Res.string.practise, stringResource(kind.nameText)),
        onClose = onClose,
        picture = { DrawnPicture(sprites = sprites, picture = LessonPicture) },
        buttons = {
            BuyButton(
                price = StairsTuning.LESSON_PRICE,
                affordable = climb.canPay(StairsTuning.LESSON_PRICE),
                full = null,
                onBuy = {
                    onClose()
                    onPractise(kind)
                },
            )
        },
    ) {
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
}
