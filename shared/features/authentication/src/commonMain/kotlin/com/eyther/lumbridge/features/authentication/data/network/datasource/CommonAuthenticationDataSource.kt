package com.eyther.lumbridge.features.authentication.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.authentication.data.network.config.AuthenticationRedirect
import com.eyther.lumbridge.features.authentication.data.network.mapper.toAuthenticationError
import com.eyther.lumbridge.features.authentication.data.network.mapper.toDomain
import com.eyther.lumbridge.features.authentication.data.network.mapper.toGoogleSignInError
import com.eyther.lumbridge.features.authentication.domain.datasource.AuthenticationDataSource
import com.eyther.lumbridge.features.authentication.domain.errors.AuthenticationError
import com.eyther.lumbridge.features.authentication.domain.model.AuthenticationStateDomain
import com.eyther.lumbridge.features.settings.domain.datasource.PushDeviceDataSource
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.OtpVerifyResult
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserSession
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class CommonAuthenticationDataSource(
    private val access: SupabaseAccess,
    private val pushDevices: PushDeviceDataSource,
    callbackEvents: Flow<AppResult<String>> = emptyFlow(),
) : AuthenticationDataSource {

    private val mutableSession = MutableStateFlow<AuthenticationStateDomain>(
        if (access.configured) AuthenticationStateDomain.Restoring()
        else AuthenticationStateDomain.SignedOut,
    )
    private val googleSignInResult = MutableStateFlow<AppResult<Unit>?>(null)
    private var pushRegistration: Job? = null
    private val recoveryMutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val configured: Boolean = access.configured

    init {
        access.client?.let { client ->
            scope.launch {
                client.auth.sessionStatus.collect { status ->
                    mutableSession.value = status.toDomain(previous = mutableSession.value)

                    if (status is SessionStatus.NotAuthenticated) pushRegistration?.cancel()
                    if (status is SessionStatus.Authenticated) {
                        pushRegistration?.cancel()
                        pushRegistration = scope.launch { pushDevices.syncRegistration() }
                    }
                }
            }
            scope.launch {
                callbackEvents.collect { callback ->
                    googleSignInResult.value =
                        when (callback) {
                            is AppResult.Failure -> callback
                            is AppResult.Success ->
                                safeApiCall(mapError = Exception::toGoogleSignInError) {
                                    client.auth.awaitInitialization()
                                    client.auth.exchangeCodeForSession(code = callback.value)
                                    Unit
                                }
                        }
                }
            }
        }
    }

    override fun stream(): StateFlow<AuthenticationStateDomain> = mutableSession.asStateFlow()

    override suspend fun recoverSession(): AppResult<Unit> =
        safeApiCall(mapError = Exception::toAuthenticationError) {
            recoveryMutex.withLock {
                val auth = access.requireClient().auth
                if (auth.sessionStatus.value is SessionStatus.NotAuthenticated) {
                    throw CommonError.NotAuthenticated()
                }
                // A background callback may have cancelled the SDK job. An active job already
                // owns refresh-token rotation and must never race a manual refresh.
                when {
                    auth.isAutoRefreshRunning -> {
                        // Deep sleep pauses the job's monotonic delay, so a resumed device can hold
                        // a token past its refresh point. Re-importing replaces the job, never
                        // races it.
                        val session = auth.currentSessionOrNull()
                        if (
                            auth.sessionStatus.value is SessionStatus.Authenticated &&
                                session != null &&
                                session.refreshDue()
                        )
                            auth.startAutoRefreshForCurrentSession()
                    }
                    !auth.loadFromStorage() -> {
                        // The phone may only be unable to read it for now, so nothing is deleted.
                        mutableSession.value = AuthenticationStateDomain.SignedOut
                        throw CommonError.NotAuthenticated()
                    }
                }
                access.read { Unit }
            }
        }

    override fun streamGoogleSignInResults(): Flow<AppResult<Unit>> =
        googleSignInResult.filterNotNull()

    override suspend fun signInWithGoogle(): AppResult<Unit> {
        googleSignInResult.value = null
        return safeApiCall(mapError = Exception::toGoogleSignInError) {
            val client = access.requireClient()
            client.auth.awaitInitialization()
            withContext(Dispatchers.Main) {
                client.auth.signInWith(Google, redirectUrl = AuthenticationRedirect.URL)
            }
        }
    }

    override suspend fun signIn(email: String, password: String): AppResult<Unit> {
        return safeApiCall(
            mapError = Exception::toAuthenticationError,
        ) {
            access.requireClient().auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        }
    }

    override suspend fun register(email: String, password: String): AppResult<Unit> {
        return safeApiCall(
            mapError = Exception::toAuthenticationError,
        ) {
            access.requireClient().auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            Unit
        }
    }

    override suspend fun verifyEmail(email: String, code: String): AppResult<Unit> {
        return safeApiCall(mapError = Exception::toAuthenticationError) {
            val result = access
                .requireClient()
                .auth
                .verifyEmailOtp(
                    type = OtpType.Email.EMAIL,
                    email = email,
                    token = code,
                )
            if (result !is OtpVerifyResult.Authenticated) {
                throw AuthenticationError.VerificationFailed()
            }
        }
    }

    override suspend fun resendVerificationEmail(email: String): AppResult<Unit> {
        return safeApiCall(mapError = Exception::toAuthenticationError) {
            access.requireClient().auth.resendEmail(type = OtpType.Email.SIGNUP, email = email)
        }
    }

    override suspend fun sendSignInCode(email: String): AppResult<Unit> {
        return safeApiCall(mapError = Exception::toAuthenticationError) {
            access.requireClient().auth.signInWith(OTP) {
                this.email = email
                createUser = false
            }
        }
    }

    override suspend fun signOut(): AppResult<Unit> {
        googleSignInResult.value = null
        return safeApiCall(
            mapError = Exception::toAuthenticationError,
        ) {
            pushDevices.unregisterCurrentDevice()
            access.requireClient().auth.signOut()
            mutableSession.value = AuthenticationStateDomain.SignedOut
        }
    }
}

// The SDK refreshes once 80% of a token's lifetime has passed.
private const val SDK_REFRESH_THRESHOLD = 0.8

private fun UserSession.refreshDue(): Boolean =
    expiresAt - (expiresIn * (1 - SDK_REFRESH_THRESHOLD)).seconds <= Clock.System.now()
