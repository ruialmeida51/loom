package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain

/**
 * How the cat looks at one moment.
 *
 * @param rim the line around it, for a [look] that has none of its own.
 * @param eyes null leaves them to the [look].
 */
internal data class CatPose(
    val stride: Float,
    val look: CatLook = CatLook.BLACK_CAT,
    val inAir: Boolean = false,
    val fall: Float = 0f,
    val worn: DisguiseDomain? = null,
    val rim: Color = Color(0xFFB9A4F0),
    val eyes: Color? = null,
    val blinks: Boolean = false,
    val hasFish: Boolean = false,
    val alpha: Float = 1f,
)
