package edu.cnm.deepdive.petamber.app.util

import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AlertFilterTest {

    private val buddyAbq = AlertUiModel(
        externalKey = "buddy-1",
        petName = "Buddy",
        species = "Dog",
        breed = "Golden Retriever",
        colorMarkings = "Golden",
        collarDescription = null,
        isMicrochipped = true,
        photoUrl = null,
        lastSeenTimestamp = "2026-12-07T10:00:00",
        lastSeenLatitude = 35.0844,
        lastSeenLongitude = -106.6504,
        lastSeenAddress = "123 Main St, Albuquerque, NM",
        status = AlertStatus.ACTIVE_SEARCH,
        resolutionNotes = null
    )

    private val whiskersReunited = AlertUiModel(
        externalKey = "whiskers-2",
        petName = "Whiskers",
        species = "Cat",
        breed = "Siamese",
        colorMarkings = "White",
        collarDescription = null,
        isMicrochipped = false,
        photoUrl = null,
        lastSeenTimestamp = "2026-12-07T11:00:00",
        lastSeenLatitude = 35.0944,
        lastSeenLongitude = -106.6604,
        lastSeenAddress = "456 Elm St, Albuquerque, NM",
        status = AlertStatus.REUNITED,
        resolutionNotes = "Found safe"
    )

    private val lunaSantaFe = AlertUiModel(
        externalKey = "luna-3",
        petName = "Luna",
        species = "Rabbit",
        breed = "Dutch",
        colorMarkings = "Gray",
        collarDescription = null,
        isMicrochipped = true,
        photoUrl = null,
        lastSeenTimestamp = "2026-12-07T12:00:00",
        lastSeenLatitude = 35.6870,
        lastSeenLongitude = -105.9378,
        lastSeenAddress = "Santa Fe Plaza",
        status = AlertStatus.ACTIVE_SEARCH,
        resolutionNotes = null
    )

    private val sample = listOf(buddyAbq, whiskersReunited, lunaSantaFe)

    @Test
    fun filter_byStatus_returnsMatchingOnly() {
        val result = AlertFilter.filter(sample, status = AlertStatus.REUNITED)
        assertEquals(listOf(whiskersReunited), result)
    }

    @Test
    fun filter_byQuery_matchesNameBreedOrAddressCaseInsensitively() {
        assertEquals(listOf(buddyAbq), AlertFilter.filter(sample, query = "retriever"))
        assertEquals(listOf(lunaSantaFe), AlertFilter.filter(sample, query = "plaza"))
    }

    @Test
    fun filter_byRadiusMiles_excludesDistantAlerts() {
        val result = AlertFilter.filter(
            alerts = sample,
            centerLat = 35.0844,
            centerLon = -106.6504,
            radiusMiles = 5.0
        )
        assertEquals(listOf(buddyAbq, whiskersReunited), result)
    }

    @Test
    fun filter_combinedStatusQueryAndRadius_appliesAllPredicates() {
        val result = AlertFilter.filter(
            alerts = sample,
            query = "abq",
            status = AlertStatus.ACTIVE_SEARCH,
            centerLat = 35.0844,
            centerLon = -106.6504,
            radiusMiles = 5.0
        )
        assertEquals(emptyList<AlertUiModel>(), result)

        val matched = AlertFilter.filter(
            alerts = sample,
            query = "Albuquerque",
            status = AlertStatus.ACTIVE_SEARCH,
            centerLat = 35.0844,
            centerLon = -106.6504,
            radiusMiles = 5.0
        )
        assertEquals(listOf(buddyAbq), matched)
    }
}
