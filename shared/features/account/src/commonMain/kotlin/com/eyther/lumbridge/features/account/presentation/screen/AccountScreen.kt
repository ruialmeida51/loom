package com.eyther.lumbridge.features.account.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.domain.AppLanguage
import com.eyther.lumbridge.core.presentation.APP_VERSION_NAME
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.GroupLabel
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.ToneNavigationCard
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.picture.rememberPicturePicker
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.features.account.generated.resources.Res
import com.eyther.lumbridge.features.account.generated.resources.account_deletion_description
import com.eyther.lumbridge.features.account.generated.resources.admin_description
import com.eyther.lumbridge.features.account.generated.resources.admin_only_you
import com.eyther.lumbridge.features.account.generated.resources.admin_title
import com.eyther.lumbridge.features.account.generated.resources.app_version
import com.eyther.lumbridge.features.account.generated.resources.appearance_title
import com.eyther.lumbridge.features.account.generated.resources.delete_account
import com.eyther.lumbridge.features.account.generated.resources.language_title
import com.eyther.lumbridge.features.account.generated.resources.notifications_blocked_description
import com.eyther.lumbridge.features.account.generated.resources.notifications_description
import com.eyther.lumbridge.features.account.generated.resources.notifications_title
import com.eyther.lumbridge.features.account.generated.resources.payment_details_empty
import com.eyther.lumbridge.features.account.generated.resources.payment_details_title
import com.eyther.lumbridge.features.account.generated.resources.preferences_title
import com.eyther.lumbridge.features.account.generated.resources.privacy_title
import com.eyther.lumbridge.features.account.generated.resources.retry
import com.eyther.lumbridge.features.account.generated.resources.sign_out
import com.eyther.lumbridge.features.account.generated.resources.usage_data_description
import com.eyther.lumbridge.features.account.generated.resources.usage_data_title
import com.eyther.lumbridge.features.account.presentation.components.MenuPreferenceRow
import com.eyther.lumbridge.features.account.presentation.components.ProfilePictureHeader
import com.eyther.lumbridge.features.account.presentation.mapper.languageLabel
import com.eyther.lumbridge.features.account.presentation.mapper.themeLabel
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.AccountScreenViewModelContract
import com.eyther.lumbridge.features.legal.domain.model.LegalDocumentDomain
import com.eyther.lumbridge.features.legal.presentation.components.LegalRows
import com.eyther.lumbridge.features.settings.domain.model.SettingsDomain
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountScreen(
    viewModel: AccountScreenViewModelContract,
    email: String,
    onSignOut: () -> Unit,
    onUsageData: () -> Unit,
    onAllowNotifications: () -> Unit,
    onAdmin: () -> Unit,
    notificationsBlocked: Boolean = false,
    onOpenLegalDocument: (document: LegalDocumentDomain) -> Unit,
    signingOut: Boolean = false,
    signOutError: TextResource? = null,
    onSignOutDismissed: () -> Unit = {},
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val pickPicture = rememberPicturePicker(
        onPicked = viewModel::onPicturePicked,
        onError = viewModel::onPictureError,
    )
    PullToRefreshContentContainer(isRefreshing = state.refreshing, onRefresh = viewModel::onRetry) {
        InnerAccountScreen(
            userId = state.profile?.id.orEmpty(),
            avatarPath = state.profile?.avatarPath,
            hasPicture = state.hasPicture,
            canChangePicture = state.canChangePicture,
            savingPicture = state.savingPicture,
            onChangePicture = pickPicture,
            onRemovePicture = viewModel::onRemovePicture,
            nickname = state.profile?.nickname.orEmpty(),
            email = email,
            canEditNickname = state.canEditNickname,
            loading = state.loading,
            isAdmin = state.isAdmin,
            preferences = state.preferences,
            notificationsBlocked = notificationsBlocked,
            theme = state.theme,
            language = state.language,
            busy = state.busy || signingOut,
            error = state.displayError,
            onEditNickname = viewModel::onEditNickname,
            onEditPaymentDetails = viewModel::onEditPaymentDetails,
            onTheme = viewModel::onThemeSelected,
            onLanguage = viewModel::onLanguageSelected,
            onNotifications = { enabled ->
                if (enabled) onAllowNotifications() else viewModel.onNotificationsChanged(false)
            },
            onUsageData = onUsageData,
            onAdmin = onAdmin,
            onRetry = viewModel::onRetry,
            onDismiss = viewModel::onDismissError,
            onSignOut = viewModel::onSignOutRequested,
            onOpenLegalDocument = onOpenLegalDocument,
        )
    }
    state.signOutConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy || signingOut,
            error = signOutError,
            confirmationTag = "confirm_sign_out",
            onConfirm = onSignOut,
            onDismiss = {
                if (!signingOut) {
                    viewModel.onSignOutCancelled()
                    onSignOutDismissed()
                }
            },
        )
    }
}

@Composable
private fun InnerAccountScreen(
    userId: String,
    avatarPath: String?,
    hasPicture: Boolean,
    canChangePicture: Boolean,
    savingPicture: Boolean,
    onChangePicture: () -> Unit,
    onRemovePicture: () -> Unit,
    nickname: String,
    email: String,
    canEditNickname: Boolean,
    loading: Boolean,
    isAdmin: Boolean,
    preferences: SettingsDomain,
    notificationsBlocked: Boolean,
    theme: ThemeMode,
    language: AppLanguage,
    busy: Boolean,
    error: TextResource?,
    onEditNickname: () -> Unit,
    onEditPaymentDetails: () -> Unit,
    onTheme: (theme: String) -> Unit,
    onLanguage: (language: AppLanguage) -> Unit,
    onNotifications: (enabled: Boolean) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    onSignOut: () -> Unit,
    onUsageData: () -> Unit,
    onAdmin: () -> Unit,
    onOpenLegalDocument: (document: LegalDocumentDomain) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("account_content"),
        contentPadding = PaddingValues(bottom = LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        error?.let { message ->
            item {
                RetryNotice(
                    message = message,
                    onRetry = onRetry,
                    onDismiss = onDismiss,
                    retryText = stringResource(Res.string.retry),
                )
            }
        }
        if (!loading)
            item(key = "picture") {
                ProfilePictureHeader(
                    userId = userId,
                    nickname = nickname,
                    email = email,
                    avatarPath = avatarPath,
                    hasPicture = hasPicture,
                    enabled = canChangePicture,
                    saving = savingPicture,
                    onChange = onChangePicture,
                    onRemove = onRemovePicture,
                    canEditName = canEditNickname,
                    onEditName = onEditNickname,
                )
            }
        item {
            if (loading) LoadingRows()
            else
                GroupedSurface {
                    NavigationRow(
                        modifier = Modifier.testTag("edit_payment_details"),
                        title = stringResource(Res.string.payment_details_title),
                        description = stringResource(Res.string.payment_details_empty),
                        onClick = onEditPaymentDetails,
                        glyph = Glyph.MONEY,
                        enabled = canEditNickname,
                    )
                }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                GroupLabel(text = stringResource(Res.string.preferences_title))
                GroupedSurface {
                    MenuPreferenceRow(
                        title = stringResource(Res.string.appearance_title),
                        glyph = Glyph.MOON,
                        choices = ThemeMode.entries,
                        selected = theme,
                        label = { choice -> themeLabel(choice) },
                        enabled = !busy,
                        onSelected = { choice -> onTheme(choice.name) },
                        tag = "appearance",
                    )
                    LoomDivider()
                    MenuPreferenceRow(
                        title = stringResource(Res.string.language_title),
                        glyph = Glyph.GLOBE,
                        choices = AppLanguage.entries,
                        selected = language,
                        label = { choice -> languageLabel(choice) },
                        enabled = !busy,
                        onSelected = onLanguage,
                        tag = "language",
                    )
                    LoomDivider()
                    SwitchRow(
                        title = stringResource(Res.string.notifications_title),
                        glyph = Glyph.BELL,
                        // The phone can block reminders the preference allows; say so and let
                        // the switch lead to settings.
                        description = stringResource(
                            if (notificationsBlocked && preferences.notifications)
                                Res.string.notifications_blocked_description
                            else Res.string.notifications_description,
                        ),
                        checked = preferences.notifications && !notificationsBlocked,
                        onCheckedChange = onNotifications,
                        enabled = !busy,
                    )
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                GroupLabel(text = stringResource(Res.string.privacy_title))
                GroupedSurface {
                    NavigationRow(
                        modifier = Modifier.testTag("usage_data_settings"),
                        title = stringResource(Res.string.usage_data_title),
                        description = stringResource(Res.string.usage_data_description),
                        glyph = Glyph.SHIELD,
                        onClick = onUsageData,
                        enabled = !busy,
                    )
                    LoomDivider()
                    LegalRows(onOpenDocument = onOpenLegalDocument)
                }
            }
        }
        if (isAdmin)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                    GroupLabel(text = stringResource(Res.string.admin_only_you))
                    ToneNavigationCard(
                        modifier = Modifier.testTag("open_admin"),
                        tone = LoomTone.LILAC,
                        glyph = Glyph.SERVER,
                        title = stringResource(Res.string.admin_title),
                        description = stringResource(Res.string.admin_description),
                        onClick = onAdmin,
                        enabled = !busy,
                    )
                }
            }
        item {
            GroupedSurface {
                NavigationRow(
                    modifier = Modifier.testTag("sign_out"),
                    title = stringResource(Res.string.sign_out),
                    glyph = Glyph.LOG_OUT,
                    onClick = onSignOut,
                    enabled = !busy,
                )
            }
        }
        item {
            GroupedSurface {
                NavigationRow(
                    modifier = Modifier.testTag("delete_account"),
                    title = stringResource(Res.string.delete_account),
                    description = stringResource(Res.string.account_deletion_description),
                    glyph = Glyph.DELETE,
                    glyphTint = MaterialTheme.colorScheme.error,
                    onClick = { onOpenLegalDocument(LegalDocumentDomain.ACCOUNT_DELETION) },
                    enabled = !busy,
                )
            }
        }
        item {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.app_version, APP_VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
