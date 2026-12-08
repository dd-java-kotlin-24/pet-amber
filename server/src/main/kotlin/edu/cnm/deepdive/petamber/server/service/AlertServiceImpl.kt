package edu.cnm.deepdive.petamber.server.service

import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import edu.cnm.deepdive.petamber.server.repository.AlertRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Service
@Transactional(readOnly = true)
internal class AlertServiceImpl(private val repository: AlertRepository) : AlertService {

    @Transactional
    override fun addAlert(alert: Alert, userProfile: UserProfile): Alert =
        repository.save(
            Alert().apply {
                owner = userProfile
                petName = alert.petName
                species = alert.species
                breed = alert.breed
                colorMarkings = alert.colorMarkings
                collarDescription = alert.collarDescription
                isMicrochipped = alert.isMicrochipped
                photoUrl = alert.photoUrl
                status = alert.initialStatus()
                resolutionNotes = alert.resolutionNotes
            }
        )

    @Transactional
    override fun updateAlert(alert: Alert, userProfile: UserProfile, alertId: UUID): Alert =
        repository.save(
            getOwnedAlert(userProfile, alertId).apply {
                colorMarkings = alert.colorMarkings
                collarDescription = alert.collarDescription
                isMicrochipped = alert.isMicrochipped
                photoUrl = alert.photoUrl
                status = alert.status
                resolutionNotes = alert.resolutionNotes
            }
        )

    override fun getAlert(userProfile: UserProfile, alertId: UUID): Alert =
        repository.findByExternalKey(alertId) ?: throw NoSuchElementException()

    override fun findAlerts(
        latitude: Double,
        longitude: Double,
        distance: Double
    ): List<Alert> {
        val latitudeRadians = Math.toRadians(latitude)
        return repository.findLatestSightingLocations().asSequence()
            .filter { location ->
                val sightingLatitude = Math.toRadians(location.latitude)
                val halfLatitudeDifference = (sightingLatitude - latitudeRadians) / 2
                val halfLongitudeDifference = Math.toRadians(location.longitude - longitude) / 2
                val latitudeTerm = sin(halfLatitudeDifference)
                val longitudeTerm = sin(halfLongitudeDifference)
                val haversine = latitudeTerm * latitudeTerm +
                        cos(latitudeRadians) * cos(sightingLatitude) * longitudeTerm * longitudeTerm
                val miles = 2 * EARTH_RADIUS_MILES * asin(sqrt(haversine.coerceIn(0.0, 1.0)))
                miles <= distance
            }
            .map { it.alert }
            .toList()
    }

    @Transactional
    override fun deleteAlert(userProfile: UserProfile, alertId: UUID) {
        repository.delete(getOwnedAlert(userProfile, alertId))
    }

    private fun getOwnedAlert(userProfile: UserProfile, alertId: UUID): Alert {
        val ownerId = userProfile.id ?: throw NoSuchElementException()
        return repository.findByExternalKeyAndOwner_Id(alertId, ownerId)
            ?: throw NoSuchElementException()
    }

    private companion object {
        const val EARTH_RADIUS_MILES = 3958.7613
    }
}
