package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.presentation.mapper.toWishlistsTextResource
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

/**
 * What every page about wishes needs: the lists, the people, and how loading and saving goes.
 *
 * @param loaded False until the lists came once: nothing may be shown or changed before that.
 */
data class WishlistsPageState(
    val userId: String,
    val currency: String,
    val today: LocalDate,
    val lists: WishlistsDomain = WishlistsDomain(),
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val loading: Boolean = true,
    val loaded: Boolean = false,
    val refreshing: Boolean = false,
    val busy: Boolean = false,
    val loadError: TextResource? = null,
    val actionError: TextResource? = null,
    val feedback: TextResource? = null,
) {
    val others: ImmutableList<MemberDomain> = members
        .filter { it.active && it.id != userId }
        .toImmutableList()
    val myProfile: WishlistProfileDomain = lists.profile(userId = userId)

    fun member(id: String): MemberDomain? = members.firstOrNull { it.id == id }

    /** Everyone at home but the signed-in person and [id], who the secret is kept from. */
    fun othersThan(id: String): ImmutableList<MemberDomain> =
        others.filter { it.id != id }.toImmutableList()

    fun withLists(result: AppResult<WishlistsDomain>, today: LocalDate): WishlistsPageState =
        when (result) {
            is AppResult.Success ->
                copy(
                    today = today,
                    lists = result.value,
                    loading = false,
                    loaded = true,
                    refreshing = false,
                    loadError = null,
                )
            is AppResult.Failure ->
                copy(
                    today = today,
                    loading = false,
                    refreshing = false,
                    loadError = result.error.toWishlistsTextResource(),
                )
        }

    fun withMembers(result: AppResult<List<MemberDomain>>): WishlistsPageState =
        when (result) {
            is AppResult.Success ->
                copy(
                    members = result.value.toImmutableList(),
                )
            // Names are extra here; the people themselves are House's to report.
            is AppResult.Failure -> this
        }

    /** A change that was saved, shown before the lists have loaded again. */
    fun withChangedLists(lists: WishlistsDomain): WishlistsPageState = copy(lists = lists)

    fun withFeedback(message: TextResource?): WishlistsPageState = copy(feedback = message)

    fun withoutActionError(): WishlistsPageState = copy(actionError = null)

    fun refreshing(): WishlistsPageState =
        copy(
            refreshing = true,
            loadError = null,
            actionError = null,
        )

    fun saving(): WishlistsPageState =
        copy(
            busy = true,
            actionError = null,
        )

    fun saved(result: AppResult<Unit>): WishlistsPageState =
        copy(
            busy = false,
            actionError = when (result) {
                is AppResult.Success -> null
                is AppResult.Failure -> result.error.toWishlistsTextResource()
            },
        )
}
