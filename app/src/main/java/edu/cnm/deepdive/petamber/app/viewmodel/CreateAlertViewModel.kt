package edu.cnm.deepdive.petamber.app.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.service.UiRepository

@HiltViewModel
class CreateAlertViewModel @Inject constructor(private val repository: UiRepository) : ViewModel() {

    fun submitAlert(
        petName: String,
        species: String,
        breed: String?,
        colorMarkings: String,
        collarDescription: String?,
        isMicrochipped: Boolean,
        lastSeenTimestamp: String,
        lastSeenAddress: String?,
        latitude: Double,
        longitude: Double,
        photoUrl: String? = null
    ): AlertUiModel {
        return repository.addAlert(
            petName,
            species,
            breed,
            colorMarkings,
            collarDescription,
            isMicrochipped,
            lastSeenTimestamp,
            lastSeenAddress,
            latitude,
            longitude,
            photoUrl
        )
    }
}