package com.eyther.lumbridge.core.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic roles beyond Material's: owed/positive feedback, card edges, snackbars and the stable
 * colours that tell household members apart. Text must still explain any state colour shows.
 */
@Immutable
internal data class LoomSemanticColors(
    val positive: Color,
    val positiveContainer: Color,
    val onPositiveContainer: Color,
    val cardBorder: Color,
    val cardShadow: Boolean,
    val snackbar: Color,
    val onSnackbar: Color,
    val snackbarAction: Color,
    val action: Color,
    val onAction: Color,
    val destructiveAction: Color,
    val members: List<Color>,
    val onMember: Color,
    val accents: List<Color>,
    val tones: Map<LoomTone, ToneColors>,
)

// People and homes keep one strong colour each, in light and dark alike.
private val MemberColors = listOf(
    Color(0xFF1E6B57),
    Color(0xFFB4651E),
    Color(0xFF6A58B0),
    Color(0xFF2E6FA8),
    Color(0xFFA33D6E),
    Color(0xFF5E6B1F),
)

internal val LoomLightSemanticColors = LoomSemanticColors(
    positive = Color(0xFF1E6B57),
    positiveContainer = Color(0xFFE2F0EB),
    onPositiveContainer = Color(0xFF164F40),
    cardBorder = Color.Transparent,
    cardShadow = true,
    snackbar = Color(0xFF1B1A17),
    onSnackbar = Color(0xFFF5F3EE),
    snackbarAction = Color(0xFF9FE3CC),
    action = Color(0xFF1E6B57),
    onAction = Color(0xFFFFFFFF),
    destructiveAction = Color(0xFFA2431C),
    members = MemberColors,
    onMember = Color(0xFFFFFFFF),
    accents = MemberColors,
    tones = mapOf(
        LoomTone.MINT to ToneColors(
            container = Color(0xFFDDEFE8),
            content = Color(0xFF1E6B57),
        ),
        LoomTone.PEACH to ToneColors(
            container = Color(0xFFFBE9DA),
            content = Color(0xFF8F4D12),
        ),
        LoomTone.SKY to ToneColors(
            container = Color(0xFFE1ECF6),
            content = Color(0xFF265F91),
        ),
        LoomTone.LILAC to ToneColors(
            container = Color(0xFFEBE7F7),
            content = Color(0xFF5B4AA0),
        ),
        LoomTone.ROSE to ToneColors(
            container = Color(0xFFF8E4EC),
            content = Color(0xFF943462),
        ),
        LoomTone.SAGE to ToneColors(
            container = Color(0xFFE9ECD8),
            content = Color(0xFF535F1B),
        ),
        LoomTone.BUTTER to ToneColors(
            container = Color(0xFFFBF0CF),
            content = Color(0xFF7A5900),
        ),
    ),
)
internal val LoomDarkSemanticColors = LoomSemanticColors(
    positive = Color(0xFF7FDABD),
    positiveContainer = Color(0xFF1E4D40),
    onPositiveContainer = Color(0xFFADF0D8),
    cardBorder = Color.Transparent,
    cardShadow = false,
    snackbar = Color(0xFF3A3936),
    onSnackbar = Color(0xFFEFECE6),
    snackbarAction = Color(0xFF7FDABD),
    action = Color(0xFF2B8069),
    onAction = Color(0xFFFFFFFF),
    destructiveAction = Color(0xFFB4481F),
    members = MemberColors,
    onMember = Color(0xFFFFFFFF),
    accents = listOf(
        Color(0xFF7FDABD),
        Color(0xFFF0B07A),
        Color(0xFFB8ACF0),
        Color(0xFF94C1EE),
        Color(0xFFEDA3C8),
        Color(0xFFC9D684),
    ),
    tones = mapOf(
        LoomTone.MINT to ToneColors(
            container = Color(0xFF17362D),
            content = Color(0xFF84D3B9),
        ),
        LoomTone.PEACH to ToneColors(
            container = Color(0xFF3C2A1B),
            content = Color(0xFFEFB57E),
        ),
        LoomTone.SKY to ToneColors(
            container = Color(0xFF1A2E40),
            content = Color(0xFF8FC1EE),
        ),
        LoomTone.LILAC to ToneColors(
            container = Color(0xFF2C2745),
            content = Color(0xFFC1B4F3),
        ),
        LoomTone.ROSE to ToneColors(
            container = Color(0xFF3C2130),
            content = Color(0xFFEDA3C8),
        ),
        LoomTone.SAGE to ToneColors(
            container = Color(0xFF2C301B),
            content = Color(0xFFC3CE84),
        ),
        LoomTone.BUTTER to ToneColors(
            container = Color(0xFF382F14),
            content = Color(0xFFEBC868),
        ),
    ),
)
internal val LocalLoomSemanticColors = staticCompositionLocalOf { LoomLightSemanticColors }

object LoomColors {
    val positive: Color
        @Composable get() = LocalLoomSemanticColors.current.positive

    val positiveContainer: Color
        @Composable get() = LocalLoomSemanticColors.current.positiveContainer

    val onPositiveContainer: Color
        @Composable get() = LocalLoomSemanticColors.current.onPositiveContainer

    val cardBorder: Color
        @Composable get() = LocalLoomSemanticColors.current.cardBorder

    val cardShadow: Boolean
        @Composable get() = LocalLoomSemanticColors.current.cardShadow

    val snackbar: Color
        @Composable get() = LocalLoomSemanticColors.current.snackbar

    val onSnackbar: Color
        @Composable get() = LocalLoomSemanticColors.current.onSnackbar

    val snackbarAction: Color
        @Composable get() = LocalLoomSemanticColors.current.snackbarAction

    // Fills main buttons and anything ticked or picked. Text and icons use `primary` instead.
    val action: Color
        @Composable get() = LocalLoomSemanticColors.current.action

    val onAction: Color
        @Composable get() = LocalLoomSemanticColors.current.onAction

    // Fills destructive buttons. Their text and icons elsewhere use `error` instead.
    val destructiveAction: Color
        @Composable get() = LocalLoomSemanticColors.current.destructiveAction

    val onMember: Color
        @Composable get() = LocalLoomSemanticColors.current.onMember

    /** The soft card colour of [tone] and the ink that stays readable on it. */
    @Composable
    fun tone(tone: LoomTone): ToneColors =
        LocalLoomSemanticColors.current.tones.getValue(tone)

    /**
     * One of the accent colours, for things people pick a colour for (such as an expense
     * category). Unlike [member], these are tuned to be read as ink, so they are lighter in dark.
     */
    @Composable
    fun accent(index: Int): Color {
        val palette = LocalLoomSemanticColors.current.accents
        return palette[index.mod(palette.size)]
    }

    /** A stable colour per member id, so the same person looks the same on every screen. */
    @Composable
    fun member(memberId: String): Color {
        val palette = LocalLoomSemanticColors.current.members
        return palette[memberColorIndex(memberId = memberId, size = palette.size)]
    }
}

internal fun memberColorIndex(memberId: String, size: Int): Int =
    memberId.fold(0) { hash, char -> (hash * 31 + char.code) and 0x7FFFFFFF } % size
