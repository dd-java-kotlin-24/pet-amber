package edu.cnm.deepdive.petamber.app.service.dto

import com.squareup.moshi.Json
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import edu.cnm.deepdive.petamber.app.model.SightingUiModel
import edu.cnm.deepdive.petamber.app.model.TravelDirection
import edu.cnm.deepdive.petamber.app.model.UserProfileUiModel

/**
 * Mirrors server `Alert` entity JSON (`key` for `externalKey`, optional nested `sightings`
 * and/or flattened summary fields).
 */
data class AlertDto(
    @Json(name = "key") val externalKey: String,
    val petName: String,
    val species: String,
    val breed: String? = null,
    val colorMarkings: String,
    val collarDescription: String? = null,
    val isMicrochipped: Boolean = false,
    val photoUrl: String? = null,
    val status: String = "ACTIVE_SEARCH",
    val resolutionNotes: String? = null,
    val created: String? = null,
    val updated: String? = null,
    val sightings: List<SightingDto>? = null,
    val lastSeenTimestamp: String? = null,
    val lastSeenLatitude: Double? = null,
    val lastSeenLongitude: Double? = null,
    val lastSeenAddress: String? = null
)

data class CreateAlertRequest(
    val petName: String,
    val species: String,
    val breed: String? = null,
    val colorMarkings: String,
    val collarDescription: String? = null,
    val isMicrochipped: Boolean = false,
    val photoUrl: String? = null,
    val initialSighting: CreateSightingRequest? = null
)

data class ResolveAlertRequest(
    val status: String,
    val resolutionNotes: String? = null
)

/**
 * Mirrors server `Sighting` entity JSON (`key` for `externalKey`, `timestamp` as ISO-8601 `Instant`).
 */
data class SightingDto(
    @Json(name = "key") val externalKey: String,
    val alertKey: String? = null,
    val timestamp: String,
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val photoUrl: String? = null,
    val locationDescription: String? = null,
    val direction: String? = null,
    val directionNotes: String? = null,
    val notes: String? = null
)

data class CreateSightingRequest(
    val timestamp: String,
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val photoUrl: String? = null,
    val locationDescription: String? = null,
    val direction: String? = null,
    val directionNotes: String? = null,
    val notes: String? = null
)

/**
 * Mirrors server `UserProfile` entity JSON (`key` for `externalKey`).
 * Home coordinates remain strictly client-side and are never stored on the backend.
 */
data class UserProfileDto(
    @Json(name = "key") val externalKey: String,
    val displayName: String,
    val email: String,
    val avatarUrl: String? = null,
    val phoneNumber: String? = null
)

data class UpdateProfileRequest(
    val displayName: String,
    val email: String,
    val phoneNumber: String? = null,
    val avatarUrl: String? = null
)

fun AlertDto.toUiModel(): AlertUiModel {
    val statusValue = runCatching { AlertStatus.valueOf(status) }.getOrDefault(AlertStatus.ACTIVE_SEARCH)
    val latestSighting = sightings?.firstOrNull()
    return AlertUiModel(
        externalKey = externalKey,
        petName = petName,
        species = species,
        breed = breed,
        colorMarkings = colorMarkings,
        collarDescription = collarDescription,
        isMicrochipped = isMicrochipped,
        photoUrl = photoUrl,
        lastSeenTimestamp = lastSeenTimestamp ?: latestSighting?.timestamp ?: created.orEmpty(),
        lastSeenLatitude = lastSeenLatitude ?: latestSighting?.latitude ?: 0.0,
        lastSeenLongitude = lastSeenLongitude ?: latestSighting?.longitude ?: 0.0,
        lastSeenAddress = lastSeenAddress ?: latestSighting?.address ?: latestSighting?.locationDescription,
        status = statusValue,
        resolutionNotes = resolutionNotes
    )
}

fun SightingDto.toUiModel(fallbackAlertKey: String = ""): SightingUiModel {
    val directionValue = runCatching { TravelDirection.valueOf(direction ?: "STATIONARY") }
        .getOrDefault(TravelDirection.STATIONARY)
    return SightingUiModel(
        externalKey = externalKey,
        alertKey = alertKey ?: fallbackAlertKey,
        photoUrl = photoUrl,
        sightingTimestamp = timestamp,
        latitude = latitude,
        longitude = longitude,
        locationDescription = locationDescription ?: address,
        direction = directionValue,
        directionNotes = directionNotes,
        notes = notes
    )
}

fun UserProfileDto.toUiModel(
    localHomeLatitude: Double? = null,
    localHomeLongitude: Double? = null
): UserProfileUiModel {
    return UserProfileUiModel(
        displayName = displayName,
        email = email,
        phoneNumber = phoneNumber,
        homeLatitude = localHomeLatitude,
        homeLongitude = localHomeLongitude
    )
}
