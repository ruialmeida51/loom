package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_big_pay
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_buttons
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_card_parcel
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_charm
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_charm_parcel
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_finished_charm
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_free_look
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_free_table
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_ghost_parcel
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_lesson_parcel
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_more_alterations
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_more_cards
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_other_rule
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_practice
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_quick_feet
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_treat_parcel
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_treats
import com.eyther.lumbridge.games.upstairs.generated.resources.shortcut_twice
import org.jetbrains.compose.resources.StringResource

// What lies on the way, for the middle of a sentence.
internal val ShortcutDomain.nameText: StringResource
    get() = when (this) {
        ShortcutDomain.BUTTONS -> Res.string.shortcut_buttons
        ShortcutDomain.CHARM -> Res.string.shortcut_charm
        ShortcutDomain.PRACTICE -> Res.string.shortcut_practice
        ShortcutDomain.TREATS -> Res.string.shortcut_treats
        ShortcutDomain.CARD_PARCEL -> Res.string.shortcut_card_parcel
        ShortcutDomain.TREAT_PARCEL -> Res.string.shortcut_treat_parcel
        ShortcutDomain.LESSON_PARCEL -> Res.string.shortcut_lesson_parcel
        ShortcutDomain.CHARM_PARCEL -> Res.string.shortcut_charm_parcel
        ShortcutDomain.GHOST_PARCEL -> Res.string.shortcut_ghost_parcel
        ShortcutDomain.OTHER_RULE -> Res.string.shortcut_other_rule
        ShortcutDomain.QUICK_FEET -> Res.string.shortcut_quick_feet
        ShortcutDomain.FREE_TABLE -> Res.string.shortcut_free_table
        ShortcutDomain.FREE_LOOK -> Res.string.shortcut_free_look
        ShortcutDomain.FINISHED_CHARM -> Res.string.shortcut_finished_charm
        ShortcutDomain.MORE_ALTERATIONS -> Res.string.shortcut_more_alterations
        ShortcutDomain.BIG_PAY -> Res.string.shortcut_big_pay
        ShortcutDomain.MORE_CARDS -> Res.string.shortcut_more_cards
        ShortcutDomain.TWICE -> Res.string.shortcut_twice
    }
