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

interface AlertService {
    /**
     * Adds a new alert to the database.
     *
     * @param alert The [Alert] to be added.
     * @param userProfile The user profile associated with the alert.
     * @return The newly added alert.
     */
    fun addAlert(alert: Alert, userProfile: UserProfile): Alert

    /**
     * Updates an existing alert in the database.
     *
     * @param alert The updated [Alert].
     * @param userProfile The [UserProfile] associated with the alert.
     * @param alertId The ID of the alert to be updated.
     * @return The updated alert.
     * @throws NoSuchElementException If the provided alert ID does not match the ID of an alert in
     * the database or the given user profile is not the originator of the alert.
     */
    fun updateAlert(alert: Alert, userProfile: UserProfile, alertId: UUID): Alert

    /**
     * Retrieves an alert by its external ID. The requesting user need not own the alert.
     *
     * @param userProfile The [UserProfile] requesting the alert.
     * @param alertId The ID of the alert to be retrieved.
     * @return The retrieved [Alert].
     * @throws NoSuchElementException If the provided alert ID does not match any alert in the database.
     */
    fun getAlert(userProfile: UserProfile, alertId: UUID): Alert

    /**
     * Finds alert statuses for alerts located within the specified distance of the given coordinates.
     * Each alert is located using its latest sighting. Alerts without sightings are excluded.
     *
     * @param latitute The latitude of the search center.
     * @param longitude The longitude of the search center.
     * @param distance The inclusive search radius in statute miles.
     * @return A set of alert statuses for alerts found within the specified distance.
     */
    fun findAlerts(latitute: Double, longitude: Double, distance: Double): Set<Alert.Status>

    /**
     * Deletes an alert from the database based on the provided user profile and alert ID.
     *
     * @param userProfile The [UserProfile] associated with the alert.
     * @param alertId The `key` of the ID of the alert to be deleted.
     * @throws NoSuchElementException If the provided alert ID does not match the ID of an alert in
     * the database or the given user profile is not the originator of the alert.
     */
    fun deleteAlert(userProfile: UserProfile, alertId: UUID)
}

@Service
@Transactional(readOnly = true)
internal class AlertServiceImpl(private val repository: AlertRepository) : AlertService {

    @Transactional
    override fun addAlert(alert: Alert, userProfile: UserProfile): Alert = repository.save(
        Alert(
            owner = userProfile,
            petName = alert.petName,
            species = alert.species,
            breed = alert.breed,
            colorMarkings = alert.colorMarkings,
            collarDescription = alert.collarDescription,
            isMicrochipped = alert.isMicrochipped,
            photoUrl = alert.photoUrl,
            status = alert.status,
            resolutionNotes = alert.resolutionNotes
        )
    )

    @Transactional
    override fun updateAlert(alert: Alert, userProfile: UserProfile, alertId: UUID): Alert =
        getOwnedAlert(userProfile, alertId).apply {
            petName = alert.petName
            species = alert.species
            breed = alert.breed
            colorMarkings = alert.colorMarkings
            collarDescription = alert.collarDescription
            isMicrochipped = alert.isMicrochipped
            photoUrl = alert.photoUrl
            status = alert.status
            resolutionNotes = alert.resolutionNotes
        }

    override fun getAlert(userProfile: UserProfile, alertId: UUID): Alert =
        repository.findByExternalKey(alertId) ?: throw NoSuchElementException()

    override fun findAlerts(latitute: Double, longitude: Double, distance: Double): Set<Alert.Status> {
        val latitudeRadians = Math.toRadians(latitute)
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
            .map { it.status }
            .toSet()
    }

    @Transactional
    override fun deleteAlert(userProfile: UserProfile, alertId: UUID) {
        repository.delete(getOwnedAlert(userProfile, alertId))
    }

    private fun getOwnedAlert(userProfile: UserProfile, alertId: UUID): Alert {
        val ownerId = userProfile.id ?: throw NoSuchElementException()
        return repository.findByExternalKeyAndOwner_Id(alertId, ownerId) ?: throw NoSuchElementException()
    }

    private companion object {
        const val EARTH_RADIUS_MILES = 3958.7613
    }
}
