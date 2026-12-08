package edu.cnm.deepdive.petamber.server.service

import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.model.entity.Sighting
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import edu.cnm.deepdive.petamber.server.repository.AlertRepository
import edu.cnm.deepdive.petamber.server.repository.SightingRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
internal class SightingServiceImpl(
    private val sightingRepository: SightingRepository,
    private val alertRepository: AlertRepository
) : SightingService {

    override fun getSighting(alertId: UUID, sightingId: UUID, userProfile: UserProfile): Sighting =
        findSighting(alertId, sightingId)

    override fun listSightings(alertId: UUID, userProfile: UserProfile): List<Sighting> =
        sightingRepository.findByAlertOrderBySightingTimestampDesc(findAlert(alertId))

    @Transactional
    override fun addSighting(alertId: UUID, userProfile: UserProfile, sighting: Sighting): Sighting =
        sightingRepository.save(
            Sighting(
                alert = findAlert(alertId),
                spotter = userProfile,
                sightingTimestamp = sighting.sightingTimestamp,
                latitude = sighting.latitude,
                longitude = sighting.longitude,
                address = sighting.address,
                photoUrl = sighting.photoUrl,
                locationDescription = sighting.locationDescription,
                direction = sighting.direction,
                directionNotes = sighting.directionNotes,
                notes = sighting.notes
            )
        )

    @Transactional
    override fun updateSighting(alertId: UUID, sightingId: UUID, userProfile: UserProfile, sighting: Sighting): Sighting {
        val stored = findSighting(alertId, sightingId)
        val requesterId = userProfile.id
        if (requesterId == null || requesterId != stored.spotter.id) {
            throw NoSuchElementException("Sighting not found.")
        }
        return sightingRepository.save(
            stored.apply {
                photoUrl = sighting.photoUrl
                locationDescription = sighting.locationDescription
                direction = sighting.direction
                directionNotes = sighting.directionNotes
                notes = sighting.notes
            }
        )
    }

    @Transactional
    override fun deleteSighting(alertId: UUID, sightingId: UUID, userProfile: UserProfile) {
        val stored = findSighting(alertId, sightingId)
        val requesterId = userProfile.id
        if (requesterId == null || (requesterId != stored.spotter.id && requesterId != stored.alert.owner.id)) {
            throw NoSuchElementException("Sighting not found.")
        }
        sightingRepository.delete(stored)
    }

    private fun findAlert(alertId: UUID): Alert =
        alertRepository.findByExternalKey(alertId) ?: throw NoSuchElementException("Alert not found.")

    private fun findSighting(alertId: UUID, sightingId: UUID): Sighting =
        sightingRepository.findByExternalKeyAndAlert_ExternalKey(sightingId, alertId)
            ?: throw NoSuchElementException("Sighting not found.")
}
