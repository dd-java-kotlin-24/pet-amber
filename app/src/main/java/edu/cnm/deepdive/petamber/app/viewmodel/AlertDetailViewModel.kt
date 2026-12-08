package edu.cnm.deepdive.petamber.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.model.SightingUiModel
import edu.cnm.deepdive.petamber.app.model.TravelDirection
import edu.cnm.deepdive.petamber.app.service.UiRepository
import javax.inject.Inject

@HiltViewModel
class AlertDetailViewModel @Inject constructor(private val repository: UiRepository) : ViewModel() {

    fun getAlert(alertKey: String): LiveData<AlertUiModel?> = repository.getAlertByKey(alertKey)

    fun getSightings(alertKey: String): LiveData<List<SightingUiModel>> = repository.getSightingsForAlert(alertKey)

    fun resolveAlert(alertKey: String, status: AlertStatus, resolutionNotes: String?) = repository.resolveAlert(alertKey, status, resolutionNotes)

    fun reportSighting(
        alertKey: String,
        direction: TravelDirection,
        directionNotes: String?,
        locationDescription: String?,
        notes: String?,
        latitude: Double = 35.0844,
        longitude: Double = -106.6504,
        photoUrl: String? = null
    ) = repository.addSighting(
        alertKey,
        direction,
        directionNotes,
        locationDescription,
        notes,
        latitude,
        longitude,
        photoUrl
    )

}