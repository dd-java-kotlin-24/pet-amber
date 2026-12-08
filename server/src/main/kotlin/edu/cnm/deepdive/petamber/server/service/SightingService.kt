package edu.cnm.deepdive.petamber.server.service

import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.model.entity.Sighting
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import java.util.UUID


interface SightingService {
    /**
     * Retrieves a sighting for the specified alert, if the alert is owned by the specified user.
     *
     * @param userProfile The user profile of the user requesting the sighting.
     * @param alertId The ID of the alert for which the sighting is being retrieved.
     * @return The sighting for the specified alert, if the alert is owned by the specified user.
     */
    fun getSighting(userProfile: UserProfile, alertId: UUID): Sighting

    /**
     * Adds a sighting to the specified alert, if the alert is owned by the specified user.
     *
     * @param sighting The sighting to be added.
     * @param alert The alert to which the sighting is being added.
     * @param userProfile The user profile of the user adding the sighting.
     * @return The added sighting.
     */
    fun addSighting(sighting: Sighting, alert: Alert, userProfile: UserProfile): Sighting

    /**
     * Creates a sighting for the specified alert, if the alert is owned by the specified user.
     *
     * @param userProfile The user profile of the user creating the sighting.
     * @param alertId The ID of the alert for which the sighting is being created.
     * @param sighting The sighting to be created.
     * @return The created sighting.
     */
    fun createSighting(userProfile: UserProfile, alertId: UUID, sighting: Sighting): Sighting

    /**
     * Updates a sighting for the specified alert, if the alert is owned by the specified user.
     *
     * @param sighting The sighting to be updated.
     * @param alertId The ID of the alert for which the sighting is being updated.
     * @param userProfile The user profile of the user updating the sighting.
     * @return The updated sighting.
     */
    fun updateSighting(sighting: Sighting, alertId: UUID, userProfile: UserProfile): Sighting

    /**
     * Deletes a sighting for the specified alert, if the alert is owned by the specified user.
     *
     * @param sighting The sighting to be deleted.
     * @param userProfile The user profile of the user deleting the sighting.
     * @param alertId The ID of the alert for which the sighting is being deleted.
     */
    fun deleteSighting(sighting: Sighting, userProfile: UserProfile, alertId: UUID)
}