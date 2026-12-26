package com.eyther.lumbridge.features.tasks.presentation.model

/** Something that can be one person's. [personId] is null for nobody in particular. */
interface PersonalUi {
    val personId: String?

    /** Whether it is on show for [id]; what nobody has is only everyone's. */
    fun isFor(id: String?): Boolean = id == null || personId == id
}
