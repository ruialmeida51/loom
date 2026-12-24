package com.eyther.lumbridge.core.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.resources.TextResource

import com.eyther.lumbridge.core.presentation.theme.LoomTone

/** What happened to a form while the person was away. Nothing went wrong, so it isn't an error. */
@Composable
fun DraftNotice(message: TextResource) {
    ToneNotice(tone = LoomTone.BUTTER, glyph = Glyph.CLOCK, text = message.getString())
}
