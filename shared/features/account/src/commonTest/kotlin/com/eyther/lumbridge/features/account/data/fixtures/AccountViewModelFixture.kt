package com.eyther.lumbridge.features.account.data.fixtures

import com.eyther.lumbridge.core.domain.AppLanguage
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.account.domain.datasource.PaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.usecase.GetPaymentHandlesUseCase
import com.eyther.lumbridge.features.account.domain.usecase.GetProfileStreamUseCase
import com.eyther.lumbridge.features.account.domain.usecase.SavePaymentHandlesUseCase
import com.eyther.lumbridge.features.account.domain.usecase.SetProfilePictureUseCase
import com.eyther.lumbridge.features.account.domain.usecase.UpdateNicknameUseCase
import com.eyther.lumbridge.features.account.presentation.viewmodel.AccountScreenViewModel
import com.eyther.lumbridge.features.account.presentation.viewmodel.contracts.AccountScreenViewModelContract
import com.eyther.lumbridge.features.admin.domain.datasource.AdminDataSource
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain
import com.eyther.lumbridge.features.admin.domain.usecase.GetAdminAccessUseCase
import com.eyther.lumbridge.features.settings.domain.datasource.SettingsDataSource
import com.eyther.lumbridge.features.settings.domain.model.NotificationPermissionDomain
import com.eyther.lumbridge.features.settings.domain.model.SettingsDomain
import com.eyther.lumbridge.features.settings.domain.usecase.GetAppLanguageStreamUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.GetSettingsStreamUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.SetLanguageUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.SetNotificationsUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.SetThemeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class AccountViewModelFixture(private val paymentHandles: PaymentHandlesDataSource) {
    private val profiles = FakeProfileDataSource()
    private val settings = object : SettingsDataSource {
        override fun stream(): StateFlow<SettingsDomain> = MutableStateFlow(SettingsDomain())

        override fun streamLanguage(): StateFlow<AppLanguage> =
            MutableStateFlow(AppLanguage.SYSTEM)

        override suspend fun setTheme(value: String): AppResult<Unit> = error("Not used")

        override suspend fun setLanguage(language: AppLanguage): AppResult<Unit> =
            error("Not used")

        override suspend fun setNotifications(enabled: Boolean): AppResult<Unit> =
            error("Not used")

        override suspend fun getNotificationPermission(): AppResult<NotificationPermissionDomain> =
            error("Not used")

        override suspend fun markNotificationPrimeAnswered(): AppResult<Unit> = error("Not used")

        override suspend fun openNotificationSettings(): AppResult<Unit> = error("Not used")
    }
    private val admin = object : AdminDataSource {
        override suspend fun isAdmin(): AppResult<Boolean> = AppResult.Success(false)

        override suspend fun getStatistics(): AppResult<AdminStatisticsDomain> = error("Not used")

        override suspend fun getHealth(): AppResult<AdminHealthDomain> = error("Not used")
    }

    fun viewModel(): AccountScreenViewModel = AccountScreenViewModel(
        params = AccountScreenViewModelContract.Params(userId = "member"),
        getProfileStreamUseCase = GetProfileStreamUseCase(profileDataSource = profiles),
        updateNicknameUseCase = UpdateNicknameUseCase(profileDataSource = profiles),
        getSettingsStreamUseCase = GetSettingsStreamUseCase(settingsDataSource = settings),
        setThemeUseCase = SetThemeUseCase(settingsDataSource = settings),
        getAppLanguageStreamUseCase = GetAppLanguageStreamUseCase(settingsDataSource = settings),
        setLanguageUseCase = SetLanguageUseCase(settingsDataSource = settings),
        setNotificationsUseCase = SetNotificationsUseCase(settingsDataSource = settings),
        setProfilePictureUseCase = SetProfilePictureUseCase(profileDataSource = profiles),
        getPaymentHandlesUseCase = GetPaymentHandlesUseCase(
            paymentHandlesDataSource = paymentHandles,
        ),
        savePaymentHandlesUseCase = SavePaymentHandlesUseCase(
            paymentHandlesDataSource = paymentHandles,
        ),
        getAdminAccessUseCase = GetAdminAccessUseCase(adminDataSource = admin),
        logManager = LogManager(),
    )
}
