package edu.cnm.deepdive.petamber.app.service.session

import android.app.Activity
import edu.cnm.deepdive.petamber.app.model.UserProfileUiModel
import kotlinx.coroutines.flow.StateFlow

interface SessionManager {
    val state: StateFlow<SessionState>
    val currentUser: UserProfileUiModel?

    suspend fun signInSilently(activity: Activity): UserProfileUiModel?
    suspend fun signIn(activity: Activity): UserProfileUiModel
    suspend fun getAuthorizationHeader(activity: Activity): String
    suspend fun signOut()
}
