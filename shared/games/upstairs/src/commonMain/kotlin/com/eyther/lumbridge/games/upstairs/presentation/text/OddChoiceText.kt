package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.OddRoomDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_bath_first
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_bath_first_does
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_bath_second
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_bath_second_does
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_portrait_first
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_portrait_first_does
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_portrait_second
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_portrait_second_does
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_sleeper_first
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_sleeper_first_does
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_sleeper_second
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_sleeper_second_does
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_stairs_down_first
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_stairs_down_first_does
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_stairs_down_second
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_stairs_down_second_does
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_telephone_first
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_telephone_first_does
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_telephone_second
import com.eyther.lumbridge.games.upstairs.generated.resources.odd_telephone_second_does
import org.jetbrains.compose.resources.StringResource

/** What one way out of an odd room is called, and what it does. */
internal data class OddChoiceText(val name: StringResource, val does: StringResource)

internal val OddRoomDomain.choiceTexts: List<OddChoiceText>
    get() = when (this) {
        OddRoomDomain.SLEEPER -> listOf(
            OddChoiceText(
                name = Res.string.odd_sleeper_first,
                does = Res.string.odd_sleeper_first_does,
            ),
            OddChoiceText(
                name = Res.string.odd_sleeper_second,
                does = Res.string.odd_sleeper_second_does,
            ),
        )
        OddRoomDomain.PORTRAIT -> listOf(
            OddChoiceText(
                name = Res.string.odd_portrait_first,
                does = Res.string.odd_portrait_first_does,
            ),
            OddChoiceText(
                name = Res.string.odd_portrait_second,
                does = Res.string.odd_portrait_second_does,
            ),
        )
        OddRoomDomain.BATH -> listOf(
            OddChoiceText(
                name = Res.string.odd_bath_first,
                does = Res.string.odd_bath_first_does,
            ),
            OddChoiceText(
                name = Res.string.odd_bath_second,
                does = Res.string.odd_bath_second_does,
            ),
        )
        OddRoomDomain.STAIRS_DOWN -> listOf(
            OddChoiceText(
                name = Res.string.odd_stairs_down_first,
                does = Res.string.odd_stairs_down_first_does,
            ),
            OddChoiceText(
                name = Res.string.odd_stairs_down_second,
                does = Res.string.odd_stairs_down_second_does,
            ),
        )
        OddRoomDomain.TELEPHONE -> listOf(
            OddChoiceText(
                name = Res.string.odd_telephone_first,
                does = Res.string.odd_telephone_first_does,
            ),
            OddChoiceText(
                name = Res.string.odd_telephone_second,
                does = Res.string.odd_telephone_second_does,
            ),
        )
    }
