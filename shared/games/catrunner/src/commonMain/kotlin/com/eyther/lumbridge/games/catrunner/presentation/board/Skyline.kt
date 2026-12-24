package com.eyther.lumbridge.games.catrunner.presentation.board

/** @param tops ten of them, each as likely as the next. */
internal enum class Skyline(val tops: List<TownTop>) {
    TOWN(
        List(4) { TownTop.POINTED } + List(2) { TownTop.CHIMNEY } + TownTop.DOME +
            List(3) { TownTop.FLAT },
    ),
    GARDENS(List(6) { TownTop.TREE } + List(3) { TownTop.POINTED } + TownTop.CHIMNEY),
    MARKET(List(6) { TownTop.TENT } + List(2) { TownTop.DOME } + List(2) { TownTop.FLAT }),
    HARBOUR(List(3) { TownTop.CRANE } + List(3) { TownTop.MAST } + List(4) { TownTop.FLAT }),
    SNOW(List(5) { TownTop.SNOWED } + List(5) { TownTop.FIR }),
}
