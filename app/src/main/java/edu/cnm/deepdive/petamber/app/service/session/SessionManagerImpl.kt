package edu.cnm.deepdive.petamber.app.service.session

import android.app.Activity
import edu.cnm.deepdive.petamber.app.model.AuthCredential
import edu.cnm.deepdive.petamber.app.model.UserProfileUiModel
import edu.cnm.deepdive.petamber.app.service.UiRepository
import edu.cnm.deepdive.petamber.app.service.api.AuthInterceptor
import edu.cnm.deepdive.petamber.app.service.auth.AuthRepository
import edu.cnm.deepdive.petamber.app.service.auth.TokenParser
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class SessionManagerImpl @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenParser: TokenParser,
    private val authInterceptor: AuthInterceptor,
    private val uiRepository: UiRepository
) : SessionManager {

    private val sessionMutex = Mutex()
    private val mutableState = MutableStateFlow<SessionState>(SessionState.SignedOut)
    override val state: StateFlow<SessionState> = mutableState.asStateFlow()
    override val currentUser: UserProfileUiModel? get() = (state.value as? SessionState.SignedIn)?.user

    override suspend fun signInSilently(activity: Activity) = sessionMutex.withLock {
        runCatching {
            val cred = authRepository.signInQuickly(activity)
            activateSession(cred)
        }.getOrNull()
    }

    override suspend fun signIn(activity: Activity) = sessionMutex.withLock {
        val cred = try {
            authRepository.signInQuickly(activity)
        } catch (_: AuthRepository.SignInRequiredException) {
            authRepository.signIn(activity)
        }
        activateSession(cred)
    }

    private suspend fun activateSession(credential: AuthCredential): UserProfileUiModel {
        val displayName = tokenParser.extractName(credential.idToken)
        val email = tokenParser.extractEmail(credential.idToken) ?: ""
        authInterceptor.setToken(credential.idToken)
        uiRepository.onSignedIn(defaultDisplayName = displayName, email = email)
        val user = uiRepository.profile.value ?: UserProfileUiModel(
            displayName = displayName,
            email = email,
            phoneNumber = null,
            homeLatitude = null,
            homeLongitude = null
        )
        mutableState.value = SessionState.SignedIn(user, credential)
        return user
    }

    override suspend fun getAuthorizationHeader(activity: Activity): String = sessionMutex.withLock {
        val session = checkNotNull(state.value as? SessionState.SignedIn) { "An active session is required" }
        val credential = authRepository.refreshToken(activity, session.credential)
        check(credential.subject == session.credential.subject) { "Refreshed credential belongs to a different account" }
        authInterceptor.setToken(credential.idToken)
        mutableState.value = session.copy(credential = credential)
        "Bearer ${credential.idToken}"
    }

    override suspend fun signOut() = sessionMutex.withLock {
        mutableState.value = SessionState.SignedOut
        authInterceptor.clearToken()
        authRepository.signOut()
    }
}