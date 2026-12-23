package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain

/**
 * Buttons of one kind that go together.
 *
 * @param tool what they leave behind, if they were more than three.
 */
data class BoxMatch(val cells: Set<BoxCellDomain>, val tool: BoxToolDomain?)
