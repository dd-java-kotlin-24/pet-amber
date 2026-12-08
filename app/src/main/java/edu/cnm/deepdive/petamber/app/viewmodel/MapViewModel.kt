package edu.cnm.deepdive.petamber.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.model.SightingUiModel
import edu.cnm.deepdive.petamber.app.model.UserProfileUiModel
import edu.cnm.deepdive.petamber.app.service.UiRepository
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val repository: UiRepository
) : ViewModel() {

    val alerts: LiveData<List<AlertUiModel>> = repository.alerts
    val profile: LiveData<UserProfileUiModel> = repository.profile

    fun getSightingsSnapshot(alertKey: String): List<SightingUiModel> =
        repository.getSightingsSnapshot(alertKey)
}
