package edu.cnm.deepdive.petamber.server.service

import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import java.util.UUID

interface AlertService {
    /**
     * Adds a new alert to the database.
     *
     * @param alert The [Alert] to be added.
     * @param userProfile The user profile that is the owner of the alert.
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
     * @param latitude The latitude of the search center.
     * @param longitude The longitude of the search center.
     * @param distance The inclusive search radius in statute miles.
     * @return A list of alerts found within the specified distance.
     */
    fun findAlerts(latitude: Double, longitude: Double, distance: Double): List<Alert>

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

