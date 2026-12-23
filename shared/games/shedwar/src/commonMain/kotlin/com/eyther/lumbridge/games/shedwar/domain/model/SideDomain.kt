package com.eyther.lumbridge.games.shedwar.domain.model

enum class SideDomain {
    YOU,
    NEIGHBOUR;

    val other: SideDomain get() = if (this == YOU) NEIGHBOUR else YOU
}
