package com.eyther.lumbridge.games.catrunner.presentation.theme

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain

// What flies about when it breaks.
internal val LootDomain.pieces: List<Color>
    get() = when (this) {
        LootDomain.VASE -> listOf(Color(0xFF5B8CD6), Color(0xFFF4F1FF))
        LootDomain.GERANIUM -> listOf(Color(0xFFC96A45), Color(0xFFE8506E), Color(0xFF5FA35A))
        LootDomain.GNOME -> listOf(Color(0xFFD8485A), Color(0xFFFFF6E6), Color(0xFF4B78C4))
        LootDomain.TROPHY -> listOf(Color(0xFFFFD65A), Color(0xFFC98A2E))
        LootDomain.URN -> listOf(Color(0xFF7D86A8), Color(0xFFD9DCE8))
        LootDomain.CAKE -> listOf(Color(0xFFFFFFFF), Color(0xFFF7B5C4))
        LootDomain.PUMPKIN -> listOf(Color(0xFFF08A35), Color(0xFFFFC46B))
        LootDomain.CRYSTAL_BALL -> listOf(Color(0xFFB9A4F0), Color(0xFFE8F6FF))
        LootDomain.CARTRIDGES -> listOf(Color(0xFF8E97A8), Color(0xFF7FE3C4), Color(0xFFFF7BD5))
        LootDomain.ROBOT -> listOf(Color(0xFF9FC3CF), Color(0xFFFFC94A))
        LootDomain.POPCORN -> listOf(Color(0xFFFFF3C9), Color(0xFFE2574C))
    }
