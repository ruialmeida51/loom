package com.eyther.lumbridge.games.upstairs.presentation.board

import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain

internal val UnlockDomain.picture: Picture
    get() = charm?.picture ?: hero?.picture ?: Picture("candle")
