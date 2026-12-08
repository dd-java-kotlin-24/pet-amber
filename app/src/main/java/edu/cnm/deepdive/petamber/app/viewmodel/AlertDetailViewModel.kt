package edu.cnm.deepdive.petamber.app.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.model.SightingUiModel
import edu.cnm.deepdive.petamber.app.model.TravelDirection
import edu.cnm.deepdive.petamber.app.service.UiRepository
import javax.inject.Inject

@HiltViewModel
class AlertDetailViewModel @Inject constructor(
    private val repository: UiRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    var pendingSightingPhotoUri: Uri?
        get() = savedStateHandle.get<String>(KEY_SIGHTING_PHOTO_URI)?.let(Uri::parse)
        set(value) {
            savedStateHandle[KEY_SIGHTING_PHOTO_URI] = value?.toString()
        }

    var pendingCameraUri: Uri?
        get() = savedStateHandle.get<String>(KEY_SIGHTING_CAMERA_URI)?.let(Uri::parse)
        set(value) {
            savedStateHandle[KEY_SIGHTING_CAMERA_URI] = value?.toString()
        }

    var sightingLat: Double
        get() = savedStateHandle[KEY_SIGHTING_LAT] ?: DEFAULT_LATITUDE
        set(value) {
            savedStateHandle[KEY_SIGHTING_LAT] = value
        }

    var sightingLon: Double
        get() = savedStateHandle[KEY_SIGHTING_LON] ?: DEFAULT_LONGITUDE
        set(value) {
            savedStateHandle[KEY_SIGHTING_LON] = value
        }

    fun resetSightingDraft() {
        pendingSightingPhotoUri = null
        pendingCameraUri = null
        sightingLat = DEFAULT_LATITUDE
        sightingLon = DEFAULT_LONGITUDE
    }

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

    companion object {
        private const val KEY_SIGHTING_PHOTO_URI = "sighting_photo_uri"
        private const val KEY_SIGHTING_CAMERA_URI = "sighting_camera_uri"
        private const val KEY_SIGHTING_LAT = "sighting_lat"
        private const val KEY_SIGHTING_LON = "sighting_lon"
        const val DEFAULT_LATITUDE = 35.0844
        const val DEFAULT_LONGITUDE = -106.6504
    }

}