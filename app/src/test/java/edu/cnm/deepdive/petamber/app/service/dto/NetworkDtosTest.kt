package edu.cnm.deepdive.petamber.app.service.dto

import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.TravelDirection
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NetworkDtosTest {

    @Test
    fun alertDto_toUiModel_mapsFieldsAndFallsBackUnknownStatus() {
        val dto = AlertDto(
            externalKey = "alert-1",
            petName = "Buddy",
            species = "Dog",
            breed = "Golden Retriever",
            colorMarkings = "Golden",
            collarDescription = "Red collar",
            isMicrochipped = true,
            photoUrl = "https://example.com/buddy.jpg",
            lastSeenTimestamp = "2026-12-07T12:00:00",
            lastSeenLatitude = 35.0844,
            lastSeenLongitude = -106.6504,
            lastSeenAddress = "123 Main St",
            status = "UNKNOWN_STATUS"
        )

        val ui = dto.toUiModel()
        assertEquals("alert-1", ui.externalKey)
        assertEquals("Buddy", ui.petName)
        assertEquals(AlertStatus.ACTIVE_SEARCH, ui.status)
    }

    @Test
    fun sightingDto_toUiModel_usesFallbackAlertKeyAndDirection() {
        val dto = SightingDto(
            externalKey = "sighting-1",
            alertKey = null,
            sightingTimestamp = "2026-12-07T13:00:00",
            latitude = 35.085,
            longitude = -106.651,
            direction = "INVALID_DIR"
        )

        val ui = dto.toUiModel(fallbackAlertKey = "alert-99")
        assertEquals("alert-99", ui.alertKey)
        assertEquals(TravelDirection.STATIONARY, ui.direction)
    }

    @Test
    fun userProfileDto_toUiModel_mapsCoordinates() {
        val dto = UserProfileDto(
            externalKey = "user-1",
            displayName = "Roman",
            email = "petamber2026@gmail.com",
            phoneNumber = "505-555-0100",
            latitude = 35.1,
            longitude = -106.6
        )

        val ui = dto.toUiModel()
        assertEquals("Roman", ui.displayName)
        assertEquals("petamber2026@gmail.com", ui.email)
        assertEquals(35.1, ui.homeLatitude)
        assertEquals(-106.6, ui.homeLongitude)
    }
}
