package com.eyther.lumbridge.games.buttonbox.domain.model

import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard

/** The outline of a drawer. A dot is a place where nothing lies, and buttons fall past it. */
enum class BoxShapeDomain(private val rows: List<String>) {
    FULL(List(BoxBoard.ROWS) { "#######" }),
    ROUNDED(listOf(".#####.") + List(BoxBoard.ROWS - 2) { "#######" } + ".#####."),
    WINDOW(
        listOf("#######", "#######", "#######", "##...##", "##...##") + List(3) { "#######" },
    ),
    HOURGLASS(
        listOf("#######", "#######", ".#####.", ".#####.", ".#####.", ".#####.") +
            List(2) { "#######" },
    ),
    TWO_TRAYS(List(BoxBoard.ROWS - 2) { "###.###" } + List(2) { "#######" }),
    DIAMOND(
        listOf("..###..", ".#####.", "#######", "#######", "#######", "#######") +
            listOf(".#####.", "..###.."),
    ),
    ;

    val cells: List<BoxCellDomain> = BoxBoard.everyCell.filter { cell ->
        rows[cell.row][cell.column] == '#'
    }
}
