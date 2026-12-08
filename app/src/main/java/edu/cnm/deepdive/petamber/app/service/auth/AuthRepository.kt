package edu.cnm.deepdive.petamber.app.service.auth

import android.app.Activity
import edu.cnm.deepdive.petamber.app.model.AuthCredential

interface AuthRepository {
    suspend fun signInQuickly(activity: Activity): AuthCredential
    suspend fun signIn(activity: Activity): AuthCredential
    suspend fun refreshToken(activity: Activity, credential: AuthCredential): AuthCredential
    suspend fun signOut()

    class SignInRequiredException(message: String, cause: Throwable? = null) :
        Exception(message, cause)

    class AuthException(message: String, cause: Throwable? = null) :
        Exception(message, cause)
}
