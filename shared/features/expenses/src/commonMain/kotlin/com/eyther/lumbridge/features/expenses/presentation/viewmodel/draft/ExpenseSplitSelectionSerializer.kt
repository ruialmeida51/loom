package com.eyther.lumbridge.features.expenses.presentation.viewmodel.draft

import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Lets a form's saved draft hold a split without the domain knowing about it. People are in a
 * fixed order, so the same split always reads the same.
 */
internal object ExpenseSplitSelectionSerializer : KSerializer<ExpenseSplitSelectionDomain> {
    private val draftSerializer = SplitDraft.serializer()
    override val descriptor: SerialDescriptor = draftSerializer.descriptor

    override fun serialize(encoder: Encoder, value: ExpenseSplitSelectionDomain) {
        val draft = SplitDraft(
            method = value.method,
            participants = value.participants.sorted().toSet(),
            values = value.values.toList().sortedBy { (id, _) -> id }.toMap(),
        )
        encoder.encodeSerializableValue(draftSerializer, draft)
    }

    override fun deserialize(decoder: Decoder): ExpenseSplitSelectionDomain {
        val draft = decoder.decodeSerializableValue(draftSerializer)
        return ExpenseSplitSelectionDomain(
            method = draft.method,
            participants = draft.participants,
            values = draft.values,
        )
    }
}

@Serializable
private data class SplitDraft(
    val method: ExpenseSplitMethodDomain,
    val participants: Set<String>,
    val values: Map<String, Long>,
)
