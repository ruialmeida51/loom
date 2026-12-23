package com.eyther.lumbridge.games.buttonbox.presentation.text

import com.eyther.lumbridge.games.buttonbox.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_acorn
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_acorn_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_cat
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_cat_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_eye
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_eye_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_general
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_general_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_ghost
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_ghost_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_key
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_key_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_last
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_last_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_moon
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_moon_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_pea
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_pea_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_sailor
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_sailor_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_toffee
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_toffee_story
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_tooth
import com.eyther.lumbridge.games.buttonbox.generated.resources.keep_tooth_story
import org.jetbrains.compose.resources.StringResource

internal val KeepsakeDomain.nameText: StringResource
    get() = when (this) {
        KeepsakeDomain.SAILOR -> Res.string.keep_sailor
        KeepsakeDomain.MOON -> Res.string.keep_moon
        KeepsakeDomain.TOOTH -> Res.string.keep_tooth
        KeepsakeDomain.CAT -> Res.string.keep_cat
        KeepsakeDomain.KEY -> Res.string.keep_key
        KeepsakeDomain.TOFFEE -> Res.string.keep_toffee
        KeepsakeDomain.GHOST -> Res.string.keep_ghost
        KeepsakeDomain.GENERAL -> Res.string.keep_general
        KeepsakeDomain.PEA -> Res.string.keep_pea
        KeepsakeDomain.ACORN -> Res.string.keep_acorn
        KeepsakeDomain.EYE -> Res.string.keep_eye
        KeepsakeDomain.LAST -> Res.string.keep_last
    }

internal val KeepsakeDomain.storyText: StringResource
    get() = when (this) {
        KeepsakeDomain.SAILOR -> Res.string.keep_sailor_story
        KeepsakeDomain.MOON -> Res.string.keep_moon_story
        KeepsakeDomain.TOOTH -> Res.string.keep_tooth_story
        KeepsakeDomain.CAT -> Res.string.keep_cat_story
        KeepsakeDomain.KEY -> Res.string.keep_key_story
        KeepsakeDomain.TOFFEE -> Res.string.keep_toffee_story
        KeepsakeDomain.GHOST -> Res.string.keep_ghost_story
        KeepsakeDomain.GENERAL -> Res.string.keep_general_story
        KeepsakeDomain.PEA -> Res.string.keep_pea_story
        KeepsakeDomain.ACORN -> Res.string.keep_acorn_story
        KeepsakeDomain.EYE -> Res.string.keep_eye_story
        KeepsakeDomain.LAST -> Res.string.keep_last_story
    }
