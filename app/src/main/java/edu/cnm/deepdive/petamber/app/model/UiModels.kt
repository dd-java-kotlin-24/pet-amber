package edu.cnm.deepdive.petamber.app.model

enum class AlertStatus {
    ACTIVE_SEARCH, REUNITED, CLOSED
}

enum class TravelDirection {
    NORTH, NORTHEAST, EAST, SOUTHEAST, SOUTH, SOUTHWEST, WEST, NORTHWEST, STATIONARY
}

data class AlertUiModel(
    val externalKey: String,
    val petName: String,
    val species: String,
    val breed: String?,
    val colorMarkings: String,
    val collarDescription: String?,
    val isMicrochipped: Boolean,
    val photoUrl: String? = null,
    val lastSeenTimestamp: String,
    val lastSeenLatitude: Double,
    val lastSeenLongitude: Double,
    val lastSeenAddress: String?,
    val status: AlertStatus,
    val resolutionNotes: String? = null
)

data class SightingUiModel(
    val externalKey: String,
    val alertKey: String,
    val photoUrl: String? = null,
    val sightingTimestamp: String,
    val latitude: Double,
    val longitude: Double,
    val locationDescription: String?,
    val direction: TravelDirection,
    val directionNotes: String?,
    val notes: String?
)

data class UserProfileUiModel(
    val displayName: String,
    val email: String,
    val phoneNumber: String?,
    val homeLatitude: Double?,
    val homeLongitude: Double?
)