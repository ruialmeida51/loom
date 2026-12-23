package com.eyther.lumbridge.features.wishlists.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.asApiResult
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.wishlists.data.network.mapper.toDomain
import com.eyther.lumbridge.features.wishlists.data.network.mapper.toRequest
import com.eyther.lumbridge.features.wishlists.data.network.mapper.toWishlistsError
import com.eyther.lumbridge.features.wishlists.data.network.model.request.ClaimWishRequest
import com.eyther.lumbridge.features.wishlists.data.network.model.request.ReceiveWishRequest
import com.eyther.lumbridge.features.wishlists.data.network.model.request.SetWishBuyerRequest
import com.eyther.lumbridge.features.wishlists.data.network.model.request.SetWishPaidBackRequest
import com.eyther.lumbridge.features.wishlists.data.network.model.request.WishRequest
import com.eyther.lumbridge.features.wishlists.data.network.model.request.WishlistsRequest
import com.eyther.lumbridge.features.wishlists.data.network.model.response.WishlistsResponse
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.TimeZone

class CommonWishlistsDataSource(
    private val access: SupabaseAccess,
    private val context: HouseholdContextDomain,
) : WishlistsDataSource {
    override fun stream(): Flow<AppResult<WishlistsDomain>> =
        access
            .watch {
                access
                    .requireClient()
                    .postgrest
                    .rpc(
                        function = "household_wishlists",
                        parameters = WishlistsRequest(householdId = context.id),
                    )
                    .decodeAs<WishlistsResponse>()
                    .toDomain(timeZone = TimeZone.of(context.timeZone))
            }
            .asApiResult(mapError = Exception::toWishlistsError, retryTransientFailures = true)


    override suspend fun saveWish(wish: WishDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "save_wish",
                    parameters = wish.toRequest(householdId = context.id),
                )
            }
            Unit
        }

    override suspend fun setReceived(wishId: String, received: Boolean): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "receive_wish",
                    parameters = ReceiveWishRequest(
                        householdId = context.id,
                        id = wishId,
                        received = received,
                    ),
                )
            }
            Unit
        }

    override suspend fun deleteWish(wishId: String): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "delete_wish",
                    parameters = WishRequest(
                        householdId = context.id,
                        id = wishId,
                    ),
                )
            }
            Unit
        }

    override suspend fun claim(wishId: String, amountMinor: Long?): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "claim_wish",
                    parameters = ClaimWishRequest(
                        householdId = context.id,
                        id = wishId,
                        amountMinor = amountMinor,
                    ),
                )
            }
            Unit
        }

    override suspend fun release(wishId: String): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "release_wish",
                    parameters = WishRequest(
                        householdId = context.id,
                        id = wishId,
                    ),
                )
            }
            Unit
        }

    override suspend fun setBuyer(wishId: String, userId: String): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "set_wish_buyer",
                    parameters = SetWishBuyerRequest(
                        householdId = context.id,
                        id = wishId,
                        userId = userId,
                    ),
                )
            }
            Unit
        }

    override suspend fun setPaidBack(wishId: String, paidBack: Boolean): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "set_wish_paid_back",
                    parameters = SetWishPaidBackRequest(
                        householdId = context.id,
                        id = wishId,
                        paid = paidBack,
                    ),
                )
            }
            Unit
        }

    override suspend fun remindGivers(wishId: String): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "remind_wish_givers",
                    parameters = WishRequest(
                        householdId = context.id,
                        id = wishId,
                    ),
                )
            }
            Unit
        }

    override suspend fun reveal(wishId: String): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "reveal_wish",
                    parameters = WishRequest(
                        householdId = context.id,
                        id = wishId,
                    ),
                )
            }
            Unit
        }

    override suspend fun saveIdea(idea: GiftIdeaDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "save_gift_idea",
                    parameters = idea.toRequest(householdId = context.id),
                )
            }
            Unit
        }

    override suspend fun deleteIdea(ideaId: String): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "delete_gift_idea",
                    parameters = WishRequest(
                        householdId = context.id,
                        id = ideaId,
                    ),
                )
            }
            Unit
        }

    override suspend fun saveProfile(profile: WishlistProfileDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toWishlistsError) {
            access.write { client ->
                client.postgrest.rpc(
                    function = "save_wishlist_profile",
                    parameters = profile.toRequest(householdId = context.id),
                )
            }
            Unit
        }
}
