package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_arcade_token
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_arcade_token_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_black_candle
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_black_candle_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_cracked_mug
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_cracked_mug_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_egg_timer
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_egg_timer_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_fridge_magnet
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_fridge_magnet_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_ghost_pepper
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_ghost_pepper_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_jam_jar
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_jam_jar_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_magnifying_glass
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_magnifying_glass_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_music_box
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_music_box_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_odd_sock
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_odd_sock_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_old_photograph
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_old_photograph_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_paper_clip
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_paper_clip_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_rubber_band
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_rubber_band_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_servants_bell
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_servants_bell_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_skeleton_key
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_skeleton_key_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_somebodys_tooth
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_somebodys_tooth_does
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_wooden_spoon
import com.eyther.lumbridge.games.upstairs.generated.resources.keepsake_wooden_spoon_does
import org.jetbrains.compose.resources.StringResource

internal val KeepsakeDomain.nameText: StringResource
    get() = when (this) {
        KeepsakeDomain.WOODEN_SPOON -> Res.string.keepsake_wooden_spoon
        KeepsakeDomain.ODD_SOCK -> Res.string.keepsake_odd_sock
        KeepsakeDomain.EGG_TIMER -> Res.string.keepsake_egg_timer
        KeepsakeDomain.CRACKED_MUG -> Res.string.keepsake_cracked_mug
        KeepsakeDomain.FRIDGE_MAGNET -> Res.string.keepsake_fridge_magnet
        KeepsakeDomain.SKELETON_KEY -> Res.string.keepsake_skeleton_key
        KeepsakeDomain.MUSIC_BOX -> Res.string.keepsake_music_box
        KeepsakeDomain.RUBBER_BAND -> Res.string.keepsake_rubber_band
        KeepsakeDomain.ARCADE_TOKEN -> Res.string.keepsake_arcade_token
        KeepsakeDomain.GHOST_PEPPER -> Res.string.keepsake_ghost_pepper
        KeepsakeDomain.PAPER_CLIP -> Res.string.keepsake_paper_clip
        KeepsakeDomain.BLACK_CANDLE -> Res.string.keepsake_black_candle
        KeepsakeDomain.OLD_PHOTOGRAPH -> Res.string.keepsake_old_photograph
        KeepsakeDomain.JAM_JAR -> Res.string.keepsake_jam_jar
        KeepsakeDomain.MAGNIFYING_GLASS -> Res.string.keepsake_magnifying_glass
        KeepsakeDomain.SERVANTS_BELL -> Res.string.keepsake_servants_bell
        KeepsakeDomain.SOMEBODYS_TOOTH -> Res.string.keepsake_somebodys_tooth
    }

internal val KeepsakeDomain.doesText: StringResource
    get() = when (this) {
        KeepsakeDomain.WOODEN_SPOON -> Res.string.keepsake_wooden_spoon_does
        KeepsakeDomain.ODD_SOCK -> Res.string.keepsake_odd_sock_does
        KeepsakeDomain.EGG_TIMER -> Res.string.keepsake_egg_timer_does
        KeepsakeDomain.CRACKED_MUG -> Res.string.keepsake_cracked_mug_does
        KeepsakeDomain.FRIDGE_MAGNET -> Res.string.keepsake_fridge_magnet_does
        KeepsakeDomain.SKELETON_KEY -> Res.string.keepsake_skeleton_key_does
        KeepsakeDomain.MUSIC_BOX -> Res.string.keepsake_music_box_does
        KeepsakeDomain.RUBBER_BAND -> Res.string.keepsake_rubber_band_does
        KeepsakeDomain.ARCADE_TOKEN -> Res.string.keepsake_arcade_token_does
        KeepsakeDomain.GHOST_PEPPER -> Res.string.keepsake_ghost_pepper_does
        KeepsakeDomain.PAPER_CLIP -> Res.string.keepsake_paper_clip_does
        KeepsakeDomain.BLACK_CANDLE -> Res.string.keepsake_black_candle_does
        KeepsakeDomain.OLD_PHOTOGRAPH -> Res.string.keepsake_old_photograph_does
        KeepsakeDomain.JAM_JAR -> Res.string.keepsake_jam_jar_does
        KeepsakeDomain.MAGNIFYING_GLASS -> Res.string.keepsake_magnifying_glass_does
        KeepsakeDomain.SERVANTS_BELL -> Res.string.keepsake_servants_bell_does
        KeepsakeDomain.SOMEBODYS_TOOTH -> Res.string.keepsake_somebodys_tooth_does
    }
