package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain

private const val USUAL_GAP = 2

/**
 * The way, written down. Every letter is one beat, so a phrase asks for the same presses at the
 * same moments however fast the cat is by then.
 *
 * `_` is roof with nothing on it and `.` is no roof at all. In a gap, `^` is one with a higher
 * roof after it and `v` one with a lower. On a roof, `c` is a cactus, `h` a chimney, `w` washing,
 * `t` a crate that is thrown there, `p` a pigeon, `f` a fish, `g` a golden one high above, `b`
 * something to break and `o` a power. `A` is an awning, `L` a lift and `i` ice.
 */
internal object Phrases {
    const val AWNING = 'A'
    const val LIFT = 'L'
    const val ICE = 'i'
    private const val HIGHER = '^'
    private const val LOWER = 'v'
    private val Roof = Regex("([.^v]*)([^.^v]+)")

    // From the easiest to the hardest. Later ones leave less time between two presses.
    val everyday: List<List<List<RoofPlan>>> = listOf(
        phrases(
            "______c______..______c______",
            "_____bbb_____..____fff_c______",
            "_____ffffh______^._______",
            "_______..________.v______c______",
            "_____c______g______..______",
            "_____p_______c______..______",
        ),
        phrases(
            "_____c_____c_____c______",
            "_____h_____c______...______",
            "______...______...______",
            "_____bb_c_____^._____bb_c_____",
            "______p____h______v.______",
            "______cc_______..______cc______",
        ),
        phrases(
            "_____c____c____c____c_____",
            "_____h____h_____.._____h_____",
            "_____...____^._____v.._____",
            "_____cc_____h_____...______",
            "_____p__p__p____g____...____",
            "_____c____^._____c____^._____h_____",
        ),
        phrases(
            "____c____h____c____h_____",
            "____..____..____..____..____",
            "_____cc____cc____..____h_____",
            "____...____c____...____c____",
            "_____h____c____^.____c____h____",
        ),
        phrases(
            "____c___c___c____cc____...____",
            "____..___..___...____..____",
            "____h____h____cc____^.____h____",
            "____cc____...____cc____...____",
            "____c___h____c___h____...____",
        ),
    )

    // Something to follow and something to break, and no way to go wrong.
    val rests: List<List<RoofPlan>> = phrases(
        "____fffff__bbb____",
        "___bb_bb_bb____",
        "____ff_g_ff_____",
    )

    val power: List<RoofPlan> = phrase("_____fffo_______")

    // The first of a place only shows what it is about.
    val special: Map<PlaceDomain, List<List<RoofPlan>>> = mapOf(
        PlaceDomain.ROOFTOPS to phrases(
            "____bbb_h_____bbb____",
            "_____h_____bb_h______v.______",
            "_____h____cc_____h_____",
            "____h____h____h____...____",
        ),
        PlaceDomain.GARDENS to phrases(
            "______w__________..______",
            "______w______c______",
            "_____c_____w______h_____",
            "_____w_____w_____cc_____...____",
        ),
        PlaceDomain.MARKET to phrases(
            "______..A.________",
            "_____..A.A._______c_____",
            "_____c____..A.A.A.______",
            "____h____..A.A._____cc____..A.______",
        ),
        PlaceDomain.HARBOUR to phrases(
            "______..L..______",
            "_____..L..L.._____",
            "____c____..L..L.._____h____",
            "____..L..L..L.._____cc____",
        ),
        PlaceDomain.SNOW to phrases(
            "______..iiiiiiiiii..______",
            "_____..iiiiiiciiiiii.._____",
            "____c____..iiiiihiiiiii.._____",
            "____..iiiiiciiiiiciiiii...____h____",
        ),
    )

    // Thrown on the beat, so that it is a dance once you know it.
    val chases: List<List<RoofPlan>> = phrases(
        "_____t_____t_____t_____",
        "_____t_____..____t_____t_____",
        "_____t____t____t____t_____",
        "_____t____..____t____t____t____",
    ).map { roofs -> roofs.map { it.copy(chased = true) } }

    private fun phrases(vararg written: String): List<List<RoofPlan>> = written.map(::phrase)

    private fun phrase(written: String): List<RoofPlan> = Roof.findAll(written)
        .map { found ->
            val (gap, marks) = found.destructured
            RoofPlan(
                gap = if (gap.isEmpty()) USUAL_GAP else gap.length,
                step = gap.count { it == HIGHER } - gap.count { it == LOWER },
                marks = marks,
            )
        }
        .toList()
}
