package edu.cnm.deepdive.petamber.app.viewmodel

import android.app.Activity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.petamber.app.service.session.SessionManager
import edu.cnm.deepdive.petamber.app.service.session.SessionState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    val sessionState: LiveData<SessionState> = sessionManager.state.asLiveData()

    private val _authError = MutableLiveData<String?>(null)
    val authError: LiveData<String?> = _authError

    fun trySilentSignIn(activity: Activity) {
        viewModelScope.launch {
            sessionManager.signInSilently(activity)
        }
    }

    fun signIn(activity: Activity) {
        _authError.value = null
        viewModelScope.launch {
            try {
                sessionManager.signIn(activity)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _authError.value = e.message ?: "Authentication failed"
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            sessionManager.signOut()
        }
    }

    fun clearError() {
        _authError.value = null
    }
}
