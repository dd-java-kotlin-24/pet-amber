package edu.cnm.deepdive.petamber.app.service.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.model.AuthCredential
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleAuthRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val tokenParser: TokenParser
) : AuthRepository {

    private val credentialManager: CredentialManager = CredentialManager.create(context)
    private val clientId: String = context.getString(R.string.client_id)

    override suspend fun signInQuickly(activity: Activity): AuthCredential =
        attemptSignIn(activity, filter = true, autoSelect = true)

    override suspend fun signIn(activity: Activity): AuthCredential =
        attemptSignIn(activity, filter = false, autoSelect = false)

    override suspend fun refreshToken(activity: Activity, credential: AuthCredential): AuthCredential {
        return if (!tokenParser.isExpired(credential.idToken)) {
            credential
        } else {
            attemptSignIn(activity, filter = true, autoSelect = true)
        }
    }

    override suspend fun signOut() {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }

    private suspend fun attemptSignIn(
        activity: Activity,
        filter: Boolean,
        autoSelect: Boolean
    ): AuthCredential {
        if (clientId.isBlank()) {
            throw AuthRepository.AuthException(
                "Google Web Client ID (client-id) is not configured in local.properties."
            )
        }

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(filter)
            .setAutoSelectEnabled(autoSelect)
            .setServerClientId(clientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        try {
            val result: GetCredentialResponse = credentialManager.getCredential(activity, request)

            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleCredential.idToken
                val subject = tokenParser.extractSubject(idToken)
                Log.d(TAG,idToken)
                return AuthCredential(idToken, subject)
            } else {
                throw AuthRepository.AuthException("Unexpected credential type returned.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            throw CancellationException(e.message).apply { initCause(e) }
        } catch (e: NoCredentialException) {
            throw AuthRepository.SignInRequiredException("Sign-in required", e)
        } catch (e: GetCredentialException) {
            val message = e.errorMessage?.toString() ?: "Google Sign-In failed"
            throw AuthRepository.AuthException(message, e)
        }
    }
}

private val TAG=GoogleAuthRepository::class.java.simpleName