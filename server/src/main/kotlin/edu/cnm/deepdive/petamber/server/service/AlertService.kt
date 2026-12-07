package edu.cnm.deepdive.petamber.server.service

import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import java.util.UUID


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
     * Retrieves an alert from the database based on the provided user profile and alert ID.
     *
     * @param userProfile The [UserProfile] associated with the alert.
     * @param alertId The ID of the alert to be retrieved.
     * @return The retrieved [Alert].
     * @throws NoSuchElementException If the provided `key` does not match any alert in the database.
     */
    fun getAlert(userProfile: UserProfile, alertId: UUID): Alert

    /**
     * Finds alert statuses for alerts located within the specified distance of the given coordinates.
     *
     * @param latitute The latitude of the search center.
     * @param longitude The longitude of the search center.
     * @param distance The search radius used to find nearby alerts.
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