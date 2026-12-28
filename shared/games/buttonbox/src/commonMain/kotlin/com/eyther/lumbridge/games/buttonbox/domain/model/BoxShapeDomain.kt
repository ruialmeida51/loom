package com.eyther.lumbridge.games.buttonbox.domain.model

/** The places a drawer has, row by row. Buttons fall past where there is none. */
data class BoxShapeDomain(val cells: List<BoxCellDomain>) {
    companion object {
        val FULL = BoxShapeDomain(cells = BoxCellDomain.everyCell)
    }
}
