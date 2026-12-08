package edu.cnm.deepdive.petamber.app.service.dto

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.TravelDirection
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test

class NetworkDtosTest {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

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
            lastSeenTimestamp = "2026-12-07T12:00:00Z",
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
    fun alertDto_deserializesServerKeyAndDerivesLastSeenFromSightings() {
        val json = """
            {
              "key": "srv-alert-1",
              "petName": "Max",
              "species": "Dog",
              "colorMarkings": "Brown",
              "isMicrochipped": false,
              "status": "ACTIVE_SEARCH",
              "sightings": [
                {
                  "key": "srv-sighting-1",
                  "timestamp": "2026-12-08T19:10:00Z",
                  "latitude": 35.1111,
                  "longitude": -106.6222,
                  "address": "500 Central Ave"
                }
              ]
            }
        """.trimIndent()

        val dto = moshi.adapter(AlertDto::class.java).fromJson(json)
        assertNotNull(dto)
        val ui = dto!!.toUiModel()
        assertEquals("srv-alert-1", ui.externalKey)
        assertEquals("2026-12-08T19:10:00Z", ui.lastSeenTimestamp)
        assertEquals(35.1111, ui.lastSeenLatitude, 1e-6)
        assertEquals(-106.6222, ui.lastSeenLongitude, 1e-6)
        assertEquals("500 Central Ave", ui.lastSeenAddress)
    }

    @Test
    fun sightingDto_toUiModel_usesFallbackAlertKeyAndDirection() {
        val dto = SightingDto(
            externalKey = "sighting-1",
            alertKey = null,
            timestamp = "2026-12-07T13:00:00Z",
            latitude = 35.085,
            longitude = -106.651,
            address = "100 Elm St",
            direction = "INVALID_DIR"
        )

        val ui = dto.toUiModel(fallbackAlertKey = "alert-99")
        assertEquals("alert-99", ui.alertKey)
        assertEquals("100 Elm St", ui.locationDescription)
        assertEquals(TravelDirection.STATIONARY, ui.direction)
    }

    @Test
    fun userProfileDto_toUiModel_preservesLocalHomeCoordinates() {
        val json = """
            {
              "key": "user-1",
              "displayName": "Roman",
              "email": "petamber2026@gmail.com",
              "phoneNumber": "505-555-0100"
            }
        """.trimIndent()

        val dto = moshi.adapter(UserProfileDto::class.java).fromJson(json)
        assertNotNull(dto)
        val ui = dto!!.toUiModel(localHomeLatitude = 35.1, localHomeLongitude = -106.6)
        assertEquals("Roman", ui.displayName)
        assertEquals("petamber2026@gmail.com", ui.email)
        assertEquals(35.1, ui.homeLatitude)
        assertEquals(-106.6, ui.homeLongitude)
    }
}
