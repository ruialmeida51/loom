package com.eyther.lumbridge.games.tidyup.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.tidyup.domain.model.FindDomain
import com.eyther.lumbridge.games.tidyup.domain.model.IdeaDomain
import com.eyther.lumbridge.games.tidyup.domain.model.RoomDomain
import com.eyther.lumbridge.games.tidyup.generated.resources.Res
import com.eyther.lumbridge.games.tidyup.generated.resources.find_biscuit
import com.eyther.lumbridge.games.tidyup.generated.resources.find_biscuit_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_bottle
import com.eyther.lumbridge.games.tidyup.generated.resources.find_bottle_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_clover
import com.eyther.lumbridge.games.tidyup.generated.resources.find_clover_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_duck
import com.eyther.lumbridge.games.tidyup.generated.resources.find_duck_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_eye
import com.eyther.lumbridge.games.tidyup.generated.resources.find_eye_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_jam
import com.eyther.lumbridge.games.tidyup.generated.resources.find_jam_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_key
import com.eyther.lumbridge.games.tidyup.generated.resources.find_key_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_magnet
import com.eyther.lumbridge.games.tidyup.generated.resources.find_magnet_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_music
import com.eyther.lumbridge.games.tidyup.generated.resources.find_music_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_photo
import com.eyther.lumbridge.games.tidyup.generated.resources.find_photo_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_timer
import com.eyther.lumbridge.games.tidyup.generated.resources.find_timer_text
import com.eyther.lumbridge.games.tidyup.generated.resources.find_tooth
import com.eyther.lumbridge.games.tidyup.generated.resources.find_tooth_text
import com.eyther.lumbridge.games.tidyup.generated.resources.idea_burnt
import com.eyther.lumbridge.games.tidyup.generated.resources.idea_colour
import com.eyther.lumbridge.games.tidyup.generated.resources.idea_facing
import com.eyther.lumbridge.games.tidyup.generated.resources.idea_fullness
import com.eyther.lumbridge.games.tidyup.generated.resources.idea_height
import com.eyther.lumbridge.games.tidyup.generated.resources.idea_size
import com.eyther.lumbridge.games.tidyup.generated.resources.idea_straight
import com.eyther.lumbridge.games.tidyup.generated.resources.note_bram_1
import com.eyther.lumbridge.games.tidyup.generated.resources.note_bram_2
import com.eyther.lumbridge.games.tidyup.generated.resources.note_bram_3
import com.eyther.lumbridge.games.tidyup.generated.resources.note_first
import com.eyther.lumbridge.games.tidyup.generated.resources.note_found
import com.eyther.lumbridge.games.tidyup.generated.resources.room_arcade
import com.eyther.lumbridge.games.tidyup.generated.resources.room_kitchen
import com.eyther.lumbridge.games.tidyup.generated.resources.room_odile
import com.eyther.lumbridge.games.tidyup.generated.resources.room_spare
import com.eyther.lumbridge.games.tidyup.generated.resources.room_study
import com.eyther.lumbridge.games.tidyup.generated.resources.room_toy_shop
import com.eyther.lumbridge.games.tidyup.generated.resources.room_witch
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyNotice
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val RoomDomain.nameText: StringResource
    get() = when (this) {
        RoomDomain.KITCHEN -> Res.string.room_kitchen
        RoomDomain.TOY_SHOP -> Res.string.room_toy_shop
        RoomDomain.ODILE -> Res.string.room_odile
        RoomDomain.WITCH -> Res.string.room_witch
        RoomDomain.ARCADE -> Res.string.room_arcade
        RoomDomain.STUDY -> Res.string.room_study
        RoomDomain.SPARE_ROOM -> Res.string.room_spare
    }

internal val IdeaDomain.plateText: StringResource
    get() = when (this) {
        IdeaDomain.COLOUR -> Res.string.idea_colour
        IdeaDomain.HEIGHT -> Res.string.idea_height
        IdeaDomain.FULLNESS -> Res.string.idea_fullness
        IdeaDomain.SIZE -> Res.string.idea_size
        IdeaDomain.FACING -> Res.string.idea_facing
        IdeaDomain.STRAIGHT -> Res.string.idea_straight
        IdeaDomain.BURNT -> Res.string.idea_burnt
    }

internal val FindDomain.nameText: StringResource
    get() = when (this) {
        FindDomain.DUCK -> Res.string.find_duck
        FindDomain.BISCUIT -> Res.string.find_biscuit
        FindDomain.KEY -> Res.string.find_key
        FindDomain.PHOTO -> Res.string.find_photo
        FindDomain.TOOTH -> Res.string.find_tooth
        FindDomain.CLOVER -> Res.string.find_clover
        FindDomain.MAGNET -> Res.string.find_magnet
        FindDomain.JAM -> Res.string.find_jam
        FindDomain.MUSIC -> Res.string.find_music
        FindDomain.BOTTLE -> Res.string.find_bottle
        FindDomain.TIMER -> Res.string.find_timer
        FindDomain.EYE -> Res.string.find_eye
    }

internal val FindDomain.isText: StringResource
    get() = when (this) {
        FindDomain.DUCK -> Res.string.find_duck_text
        FindDomain.BISCUIT -> Res.string.find_biscuit_text
        FindDomain.KEY -> Res.string.find_key_text
        FindDomain.PHOTO -> Res.string.find_photo_text
        FindDomain.TOOTH -> Res.string.find_tooth_text
        FindDomain.CLOVER -> Res.string.find_clover_text
        FindDomain.MAGNET -> Res.string.find_magnet_text
        FindDomain.JAM -> Res.string.find_jam_text
        FindDomain.MUSIC -> Res.string.find_music_text
        FindDomain.BOTTLE -> Res.string.find_bottle_text
        FindDomain.TIMER -> Res.string.find_timer_text
        FindDomain.EYE -> Res.string.find_eye_text
    }

@Composable
internal fun TidyNotice.text(): String = when (this) {
    is TidyNotice.HowTo -> stringResource(Res.string.note_first)
    is TidyNotice.Found -> stringResource(
        Res.string.note_found,
        stringResource(find.nameText),
        stringResource(find.isText),
    )
    is TidyNotice.BramHelped -> stringResource(BramSays[turn % BramSays.size])
}

private val BramSays = listOf(
    Res.string.note_bram_1,
    Res.string.note_bram_2,
    Res.string.note_bram_3,
)
