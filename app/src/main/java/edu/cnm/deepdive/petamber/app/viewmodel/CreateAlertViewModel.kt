package edu.cnm.deepdive.petamber.app.viewmodel

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.service.UiRepository

@HiltViewModel
class CreateAlertViewModel @Inject constructor(
    private val repository: UiRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    var selectedPhotoUri: Uri?
        get() = savedStateHandle.get<String>(KEY_SELECTED_PHOTO_URI)?.let(Uri::parse)
        set(value) {
            savedStateHandle[KEY_SELECTED_PHOTO_URI] = value?.toString()
        }

    var pendingCameraUri: Uri?
        get() = savedStateHandle.get<String>(KEY_PENDING_CAMERA_URI)?.let(Uri::parse)
        set(value) {
            savedStateHandle[KEY_PENDING_CAMERA_URI] = value?.toString()
        }

    var latitude: Double
        get() = savedStateHandle[KEY_LATITUDE] ?: DEFAULT_LATITUDE
        set(value) {
            savedStateHandle[KEY_LATITUDE] = value
        }

    var longitude: Double
        get() = savedStateHandle[KEY_LONGITUDE] ?: DEFAULT_LONGITUDE
        set(value) {
            savedStateHandle[KEY_LONGITUDE] = value
        }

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

    companion object {
        private const val KEY_SELECTED_PHOTO_URI = "selected_photo_uri"
        private const val KEY_PENDING_CAMERA_URI = "pending_camera_uri"
        private const val KEY_LATITUDE = "latitude"
        private const val KEY_LONGITUDE = "longitude"
        const val DEFAULT_LATITUDE = 35.0844
        const val DEFAULT_LONGITUDE = -106.6504
    }
}