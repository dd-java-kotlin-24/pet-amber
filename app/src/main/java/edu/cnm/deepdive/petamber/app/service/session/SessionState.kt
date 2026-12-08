package edu.cnm.deepdive.petamber.app.service.session

import edu.cnm.deepdive.petamber.app.model.AuthCredential
import edu.cnm.deepdive.petamber.app.model.UserProfileUiModel

sealed interface SessionState {
    data object SignedOut : SessionState
    data class SignedIn(
        val user: UserProfileUiModel,
        val credential: AuthCredential
    ) : SessionState
}
