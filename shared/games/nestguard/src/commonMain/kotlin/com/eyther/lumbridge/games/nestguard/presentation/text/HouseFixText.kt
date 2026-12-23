package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_cushion
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_cushion_does
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_floor
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_floor_does
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_jar
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_jar_does
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_photos
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_photos_does
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_radiator
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_radiator_does
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_window
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_window_does
import org.jetbrains.compose.resources.StringResource

internal val HouseFixDomain.nameText: StringResource
    get() = when (this) {
        HouseFixDomain.JAR -> Res.string.fix_jar
        HouseFixDomain.FLOOR -> Res.string.fix_floor
        HouseFixDomain.RADIATOR -> Res.string.fix_radiator
        HouseFixDomain.CUSHION -> Res.string.fix_cushion
        HouseFixDomain.WINDOW -> Res.string.fix_window
        HouseFixDomain.PHOTOS -> Res.string.fix_photos
    }

internal val HouseFixDomain.doesText: StringResource
    get() = when (this) {
        HouseFixDomain.JAR -> Res.string.fix_jar_does
        HouseFixDomain.FLOOR -> Res.string.fix_floor_does
        HouseFixDomain.RADIATOR -> Res.string.fix_radiator_does
        HouseFixDomain.CUSHION -> Res.string.fix_cushion_does
        HouseFixDomain.WINDOW -> Res.string.fix_window_does
        HouseFixDomain.PHOTOS -> Res.string.fix_photos_does
    }
