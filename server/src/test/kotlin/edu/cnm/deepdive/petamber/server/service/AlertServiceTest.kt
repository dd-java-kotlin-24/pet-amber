package edu.cnm.deepdive.petamber.server.service

import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import edu.cnm.deepdive.petamber.server.repository.AlertRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.AdditionalAnswers.returnsFirstArg
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import java.util.UUID

class AlertServiceTest {

    private val repository = mock(AlertRepository::class.java)
    private val service: AlertService = AlertServiceImpl(repository)
    private val owner = UserProfile().apply {
        id = 1L
        oauthKey = "owner"
        displayName = "Owner"
        email = "owner@example.test"
    }
    private val neighbor = UserProfile().apply {
        id = 2L
        oauthKey = "neighbor"
        displayName = "Neighbor"
        email = "neighbor@example.test"
    }
    private val key = UUID.randomUUID()
    private val stored = alert("Juniper", "gray").apply {
        id = 3L
        externalKey = key
    }

    @Test
    fun `add creates an alert for the supplied owner`() {
        val creationRepository = mock(AlertRepository::class.java, returnsFirstArg<Alert>())
        val created = AlertServiceImpl(creationRepository).addAlert(stored, neighbor)

        verify(creationRepository).save(created)
        assertNotSame(stored, created)
        assertSame(neighbor, created.owner)
        assertEquals(stored.petName, created.petName)
        assertNull(created.id)
        assertNull(created.externalKey)
    }

    @Test
    fun `get reads by external key for a neighbor and reports missing alerts`() {
        `when`(repository.findByExternalKey(key)).thenReturn(stored)

        assertSame(stored, service.getAlert(neighbor, key))
        assertThrows(NoSuchElementException::class.java) { service.getAlert(neighbor, UUID.randomUUID()) }
    }

    @Test
    fun `update preserves identity and rejects a caller who does not own the alert`() {
        val update = alert("Juni", "gray", Alert.Status.REUNITED).apply { owner = neighbor }
        `when`(repository.findByExternalKeyAndOwner_Id(key, 1L)).thenReturn(stored)
        `when`(repository.save(stored)).thenReturn(stored)

        assertThrows(NoSuchElementException::class.java) { service.updateAlert(update, neighbor, key) }
        assertSame(stored, service.updateAlert(update, owner, key))
        verify(repository).save(stored)
        assertSame(owner, stored.owner)
        assertEquals(key, stored.externalKey)
        assertEquals("Juniper", stored.petName)
        assertEquals(Alert.Status.REUNITED, stored.status)
    }

    @Test
    fun `delete requires ownership and deletes the stored alert`() {
        `when`(repository.findByExternalKeyAndOwner_Id(key, 1L)).thenReturn(stored)

        assertThrows(NoSuchElementException::class.java) { service.deleteAlert(neighbor, key) }
        assertThrows(NoSuchElementException::class.java) { service.deleteAlert(owner, UUID.randomUUID()) }
        service.deleteAlert(owner, key)
        verify(repository).delete(stored)
    }

    @Test
    fun `nearby search returns all matching alerts including those with the same status`() {
        val second = alert("Willow", "white")
        val reunited = alert("Cedar", "black", Alert.Status.REUNITED)
        val outside = alert("Birch", "brown", Alert.Status.CLOSED)
        `when`(repository.findLatestSightingLocations()).thenReturn(
            listOf(
                Location(stored, 0.0, 0.0),
                Location(second, 0.0, 0.001),
                Location(reunited, 0.0, 0.005),
                Location(outside, 0.0, 0.01)
            )
        )

        assertEquals(listOf(stored, second, reunited), service.findAlerts(latitude = 0.0, longitude = 0.0, distance = 0.5))
        assertEquals(listOf(stored), service.findAlerts(0.0, 0.0, 0.0))
        assertEquals(emptyList<Alert>(), service.findAlerts(1.0, 1.0, 0.5))
    }

    private fun alert(name: String, markings: String, alertStatus: Alert.Status = Alert.Status.ACTIVE_SEARCH): Alert =
        Alert().apply {
            owner = this@AlertServiceTest.owner
            petName = name
            species = "cat"
            colorMarkings = markings
            status = alertStatus
        }

    private data class Location(
        override val alert: Alert,
        override val latitude: Double,
        override val longitude: Double
    ) : AlertRepository.SightingLocation {
        override val status: Alert.Status
            get() = alert.status
    }
}
