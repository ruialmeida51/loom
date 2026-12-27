package com.eyther.lumbridge.features.household.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.picture.rememberPicturePicker
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.details_invite
import com.eyther.lumbridge.features.household.generated.resources.details_invite_active
import com.eyther.lumbridge.features.household.generated.resources.details_members
import com.eyther.lumbridge.features.household.generated.resources.details_summary
import com.eyther.lumbridge.features.household.generated.resources.management_delete_row
import com.eyther.lumbridge.features.household.generated.resources.management_last_owner_hint
import com.eyther.lumbridge.features.household.generated.resources.management_leave_row
import com.eyther.lumbridge.features.household.presentation.components.HouseholdMemberRow
import com.eyther.lumbridge.features.household.presentation.components.HouseholdPictureHeader
import com.eyther.lumbridge.features.household.presentation.model.HouseholdMemberUi
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdDetailsHostViewModelContract
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

@Composable
fun HouseholdDetailsScreen(
    viewModel: HouseholdDetailsHostViewModelContract,
    context: HouseholdContextDomain,
    onMember: (memberId: String) -> Unit,
    onAccount: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val pickPicture = rememberPicturePicker(
        onPicked = viewModel::onPicturePicked,
        onError = viewModel::onPictureError,
    )
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            SuccessSnackbar(
                message = state.successMessage,
                onDismiss = viewModel::onFeedbackDismissed,
            )
        },
    ) {
        InnerHouseholdDetailsScreen(
            householdId = context.id,
            picturePath = state.picturePath,
            canChangePicture = state.canChangePicture,
            savingPicture = state.savingPicture,
            onChangePicture = pickPicture,
            onRemovePicture = viewModel::onRemovePicture,
            name = context.name,
            currency = context.currency,
            timeZone = context.timeZone,
            members = state.memberRows,
            hasInvitation = state.invitation != null,
            loading = state.loading,
            busy = state.busy,
            isOwner = state.isOwner,
            canLeave = state.canLeave,
            error = state.displayError,
            onInvite = viewModel::onInviteOpened,
            onMember = onMember,
            onAccount = onAccount,
            onLeave = viewModel::onLeaveRequested,
            onDelete = viewModel::onDeleteRequested,
            onDismiss = viewModel::onDismissError,
        )
    }
}

@Composable
private fun InnerHouseholdDetailsScreen(
    householdId: String,
    picturePath: String?,
    canChangePicture: Boolean,
    savingPicture: Boolean,
    onChangePicture: () -> Unit,
    onRemovePicture: () -> Unit,
    name: String,
    currency: String,
    timeZone: String,
    members: ImmutableList<HouseholdMemberUi>,
    hasInvitation: Boolean,
    loading: Boolean,
    busy: Boolean,
    isOwner: Boolean,
    canLeave: Boolean,
    error: TextResource?,
    onInvite: () -> Unit,
    onMember: (memberId: String) -> Unit,
    onAccount: () -> Unit,
    onLeave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("household_details_content"),
        contentPadding = rootContentPadding(),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        item(key = "summary") {
            HouseholdPictureHeader(
                householdId = householdId,
                name = name,
                summary = stringResource(
                    Res.string.details_summary,
                    currency,
                    // "Europe/Lisbon" reads as a place: Lisbon.
                    timeZone.substringAfterLast('/').replace('_', ' '),
                ),
                picturePath = picturePath,
                enabled = canChangePicture,
                saving = savingPicture,
                onChange = onChangePicture,
                onRemove = onRemovePicture,
            )
        }
        error?.let { item(key = "error") { ErrorNotice(message = it, onDismiss = onDismiss) } }
        item(key = "members") {
            TitledGroup(
                modifier = Modifier.padding(top = LoomSpacing.small),
                title = stringResource(Res.string.details_members),
            ) {
                if (loading) LoadingCard()
                else GroupedSurface {
                    members.forEachIndexed { index, member ->
                        key(member.id) {
                            if (index > 0)
                                LoomDivider()
                            HouseholdMemberRow(
                                member = member,
                                onClick = {
                                    if (member.isCurrentUser) onAccount() else onMember(member.id)
                                },
                            )
                        }
                    }
                }
            }
        }
        if (!loading && isOwner)
            item(key = "invite") {
                GroupedSurface {
                    NavigationRow(
                        modifier = Modifier.testTag("create_invitation"),
                        title = stringResource(Res.string.details_invite),
                        description = if (hasInvitation) {
                            stringResource(Res.string.details_invite_active)
                        } else {
                            null
                        },
                        glyph = Glyph.PLUS,
                        onClick = onInvite,
                        enabled = !busy,
                    )
                }
            }
        if (!loading)
            item(key = "household_actions") {
                GroupedSurface {
                    NavigationRow(
                        modifier = Modifier.testTag("leave_household"),
                        title = stringResource(Res.string.management_leave_row),
                        description = if (canLeave) {
                            null
                        } else {
                            stringResource(Res.string.management_last_owner_hint)
                        },
                        glyph = Glyph.LOG_OUT,
                        glyphTint = MaterialTheme.colorScheme.error,
                        onClick = onLeave,
                        enabled = !busy,
                    )
                    if (isOwner) {
                        LoomDivider()
                        NavigationRow(
                            modifier = Modifier.testTag("delete_household"),
                            title = stringResource(Res.string.management_delete_row),
                            glyph = Glyph.DELETE,
                            glyphTint = MaterialTheme.colorScheme.error,
                            onClick = onDelete,
                            enabled = !busy,
                        )
                    }
                }
            }
    }
}
