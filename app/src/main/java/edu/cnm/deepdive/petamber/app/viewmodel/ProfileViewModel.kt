package edu.cnm.deepdive.petamber.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.petamber.app.model.UserProfileUiModel
import edu.cnm.deepdive.petamber.app.service.UiRepository
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(private val repository: UiRepository) : ViewModel() {

    val profile: LiveData<UserProfileUiModel> = repository.profile

    fun saveProfile(displayName: String, email: String, phoneNumber: String?, homeLatitude: Double?, homeLongitude: Double?) =
        repository.updateProfile(displayName, email, phoneNumber, homeLatitude, homeLongitude)
}