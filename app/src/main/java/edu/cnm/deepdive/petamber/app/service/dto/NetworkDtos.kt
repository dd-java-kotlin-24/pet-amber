package edu.cnm.deepdive.petamber.app.service.dto

import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.model.SightingUiModel
import edu.cnm.deepdive.petamber.app.model.TravelDirection
import edu.cnm.deepdive.petamber.app.model.UserProfileUiModel

data class AlertDto(
    val externalKey: String,
    val petName: String,
    val species: String,
    val breed: String? = null,
    val colorMarkings: String,
    val collarDescription: String? = null,
    val isMicrochipped: Boolean = false,
    val photoUrl: String? = null,
    val lastSeenTimestamp: String,
    val lastSeenLatitude: Double,
    val lastSeenLongitude: Double,
    val lastSeenAddress: String? = null,
    val status: String = "ACTIVE_SEARCH",
    val resolutionNotes: String? = null,
    val sightings: List<SightingDto>? = null
)


data class CreateAlertRequest(
    val petName: String,
    val species: String,
    val breed: String? = null,
    val colorMarkings: String,
    val collarDescription: String? = null,
    val isMicrochipped: Boolean = false,
    val photoUrl: String? = null,
    val lastSeenTimestamp: String,
    val lastSeenLatitude: Double,
    val lastSeenLongitude: Double,
    val lastSeenAddress: String? = null
)


data class ResolveAlertRequest(
    val status: String,
    val resolutionNotes: String? = null
)


data class SightingDto(
    val externalKey: String,
    val alertKey: String? = null,
    val photoUrl: String? = null,
    val sightingTimestamp: String,
    val latitude: Double,
    val longitude: Double,
    val locationDescription: String? = null,
    val direction: String? = null,
    val directionNotes: String? = null,
    val notes: String? = null
)


data class CreateSightingRequest(
    val sightingTimestamp: String,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String? = null,
    val locationDescription: String? = null,
    val direction: String,
    val directionNotes: String? = null,
    val notes: String? = null
)


data class UserProfileDto(
    val externalKey: String,
    val displayName: String,
    val email: String,
    val avatarUrl: String? = null,
    val phoneNumber: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)


data class UpdateProfileRequest(
    val displayName: String,
    val email: String,
    val phoneNumber: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

fun AlertDto.toUiModel(): AlertUiModel {
    val statusValue = runCatching { AlertStatus.valueOf(status) }.getOrDefault(AlertStatus.ACTIVE_SEARCH)
    return AlertUiModel(
        externalKey = externalKey,
        petName = petName,
        species = species,
        breed = breed,
        colorMarkings = colorMarkings,
        collarDescription = collarDescription,
        isMicrochipped = isMicrochipped,
        photoUrl = photoUrl,
        lastSeenTimestamp = lastSeenTimestamp,
        lastSeenLatitude = lastSeenLatitude,
        lastSeenLongitude = lastSeenLongitude,
        lastSeenAddress = lastSeenAddress,
        status = statusValue,
        resolutionNotes = resolutionNotes
    )
}

fun SightingDto.toUiModel(fallbackAlertKey: String = ""): SightingUiModel {
    val directionValue = runCatching { TravelDirection.valueOf(direction ?: "STATIONARY") }.getOrDefault(TravelDirection.STATIONARY)
    return SightingUiModel(
        externalKey = externalKey,
        alertKey = alertKey ?: fallbackAlertKey,
        photoUrl = photoUrl,
        sightingTimestamp = sightingTimestamp,
        latitude = latitude,
        longitude = longitude,
        locationDescription = locationDescription,
        direction = directionValue,
        directionNotes = directionNotes,
        notes = notes
    )
}

fun UserProfileDto.toUiModel(): UserProfileUiModel {
    return UserProfileUiModel(
        displayName = displayName,
        email = email,
        phoneNumber = phoneNumber,
        homeLatitude = latitude,
        homeLongitude = longitude
    )
}