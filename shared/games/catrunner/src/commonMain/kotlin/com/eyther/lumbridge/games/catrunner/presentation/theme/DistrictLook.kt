package com.eyther.lumbridge.games.catrunner.presentation.theme

import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.presentation.board.Skyline

/**
 * How one district looks.
 *
 * @param skyline what stands behind the roofs.
 * @param sun how much of it there is, from 0 to 1, as are [rain], [fog] and [snow].
 */
internal enum class DistrictLook(
    val colours: LookColours,
    val skyline: Skyline = Skyline.TOWN,
    val sun: Float = 0f,
    val rain: Float = 0f,
    val fog: Float = 0f,
    val snow: Float = 0f,
) {
    OLD_TOWN(
        LookColours(
            top = Color(0xFF1D1B52),
            bottom = Color(0xFFD9518A),
            farTown = Color(0xFF4F2A78),
            nearTown = Color(0xFF33195A),
            roof = Color(0xFF1A0D33),
            trim = Color(0xFFF27BB0),
            window = Color(0xFFFFD36B),
        ),
    ),
    GARDENS(
        LookColours(
            top = Color(0xFF0B2A4A),
            bottom = Color(0xFF58B79A),
            farTown = Color(0xFF236B69),
            nearTown = Color(0xFF14484A),
            roof = Color(0xFF0C262B),
            trim = Color(0xFF8FE3A8),
            window = Color(0xFFFFE08A),
        ),
        skyline = Skyline.GARDENS,
    ),
    MARKET(
        LookColours(
            top = Color(0xFF2A0E2E),
            bottom = Color(0xFFE8683C),
            farTown = Color(0xFF7F2C42),
            nearTown = Color(0xFF4F1A34),
            roof = Color(0xFF260B1E),
            trim = Color(0xFFFFB347),
            window = Color(0xFFFFD65A),
        ),
        skyline = Skyline.MARKET,
    ),
    HARBOUR(
        LookColours(
            top = Color(0xFF2F4A5A),
            bottom = Color(0xFFB4C6C4),
            farTown = Color(0xFF7D9A9C),
            nearTown = Color(0xFF4B6872),
            roof = Color(0xFF182933),
            trim = Color(0xFFFF9A66),
            window = Color(0xFFFFE9B0),
        ),
        skyline = Skyline.HARBOUR,
        fog = 1f,
    ),
    SNOW(
        LookColours(
            top = Color(0xFF4F7FC0),
            bottom = Color(0xFFFFD9DC),
            farTown = Color(0xFFA9BCE2),
            nearTown = Color(0xFF6F86BC),
            roof = Color(0xFF2E3A66),
            trim = Color(0xFFFFFFFF),
            window = Color(0xFFFFE08A),
        ),
        skyline = Skyline.SNOW,
        snow = 1f,
    ),
    HAUNTED(
        LookColours(
            top = Color(0xFF0E0A26),
            bottom = Color(0xFF4A2A6B),
            farTown = Color(0xFF2A1D4E),
            nearTown = Color(0xFF1C1338),
            roof = Color(0xFF120C24),
            trim = Color(0xFF8CF25A),
            window = Color(0xFFFFCB57),
        ),
        skyline = Skyline.GARDENS,
    ),
    ARCADE(
        LookColours(
            top = Color(0xFF0B1A26),
            bottom = Color(0xFF2C5A66),
            farTown = Color(0xFF17333F),
            nearTown = Color(0xFF0F232E),
            roof = Color(0xFF0A161E),
            trim = Color(0xFFFF4FA0),
            window = Color(0xFFFFE08A),
        ),
        skyline = Skyline.MARKET,
        rain = 1f,
    ),
    SPACE(
        LookColours(
            top = Color(0xFF050818),
            bottom = Color(0xFF24508A),
            farTown = Color(0xFF1C3264),
            nearTown = Color(0xFF12224A),
            roof = Color(0xFF0A1228),
            trim = Color(0xFF6FE3F2),
            window = Color(0xFFA6F2FF),
        ),
        skyline = Skyline.HARBOUR,
    ),
    FILM(
        LookColours(
            top = Color(0xFF5FC2D9),
            bottom = Color(0xFFFFF0B8),
            farTown = Color(0xFF8FC7B5),
            nearTown = Color(0xFF4F9A94),
            roof = Color(0xFF1F4550),
            trim = Color(0xFFFFE27A),
            window = Color(0xFFD9F4F2),
        ),
        sun = 1f,
    ),
}

internal val DistrictDomain.look: DistrictLook
    get() = when (this) {
        DistrictDomain.OLD_TOWN -> DistrictLook.OLD_TOWN
        DistrictDomain.GARDENS -> DistrictLook.GARDENS
        DistrictDomain.MARKET -> DistrictLook.MARKET
        DistrictDomain.HARBOUR -> DistrictLook.HARBOUR
        DistrictDomain.SNOW -> DistrictLook.SNOW
        DistrictDomain.HAUNTED -> DistrictLook.HAUNTED
        DistrictDomain.ARCADE -> DistrictLook.ARCADE
        DistrictDomain.SPACE -> DistrictLook.SPACE
        DistrictDomain.FILM -> DistrictLook.FILM
    }
