package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.presentation.theme.EyeColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.FurColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour

/**
 * What makes one runner look different from the next.
 *
 * @param rim the line around it. Null takes the light of where it is.
 * @param stripes null for one without.
 * @param jumper what it wears on its back, with the [stripes] on that instead of on the fur.
 * @param mask the band round its eyes.
 * @param longer how much longer than a cat.
 * @param floppy its ears hang, and are not a cat's.
 * @param tail how thick that is.
 * @param wears the sprite on its face, which is always there.
 */
internal enum class CatLook(
    val fur: Color,
    val rim: Color? = OutlineColour,
    val eyes: Color = EyeColour,
    val stripes: Color? = null,
    val jumper: Color? = null,
    val mask: Color? = null,
    val longer: Float = 0f,
    val floppy: Boolean = false,
    val tail: Float = 4.5f,
    val alpha: Float = 1f,
    val wears: String? = null,
) {
    BLACK_CAT(
        fur = FurColour,
        rim = null,
        stripes = Color(0xFFF4E3C0),
        jumper = Color(0xFFC9503C),
        mask = Color(0xFF5B6FA8),
    ),
    MARMALADE(fur = Color(0xFFF0913F), eyes = Color(0xFFE9FFD0), stripes = Color(0xFFC05A1C)),
    GRANNY(fur = Color(0xFFA9B0C2), stripes = Color(0xFF8289A0), wears = "granny_glasses"),
    SAUSAGE(
        fur = Color(0xFF9A5A32),
        eyes = Color(0xFFFFF6DC),
        longer = 26f,
        floppy = true,
        wears = "paper_ears",
    ),
    BARON(fur = Color(0xFFFFF8EC), eyes = Color(0xFF8FD8FF), tail = 13f, wears = "monocle"),
    GRANDAD(
        fur = Color(0xFFC6F2FF),
        rim = Color(0xFFFFFFFF),
        eyes = Color(0xFFFFFFFF),
        alpha = 0.72f,
        wears = "halo",
    ),
}

internal val RunnerDomain.look: CatLook
    get() = when (this) {
        RunnerDomain.BLACK_CAT -> CatLook.BLACK_CAT
        RunnerDomain.MARMALADE -> CatLook.MARMALADE
        RunnerDomain.GRANNY -> CatLook.GRANNY
        RunnerDomain.SAUSAGE -> CatLook.SAUSAGE
        RunnerDomain.BARON -> CatLook.BARON
        RunnerDomain.GRANDAD -> CatLook.GRANDAD
    }
