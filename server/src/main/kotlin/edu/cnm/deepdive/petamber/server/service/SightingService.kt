package edu.cnm.deepdive.petamber.server.service

import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.model.entity.Sighting
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import java.util.UUID


interface SightingService {
    /**
     * Retrieves a sighting for the specified alert.
     *
     * @param alertId the `key` for which the sighting is being retrieved.
     * @param userProfile The user profile of the user requesting the sighting.
     * @return The specified sighting.
     * @throws NoSuchElementException if the sighting does not exist or is not associated with the specified alert.
     */
    fun getSighting(alertId: UUID, sightingId: UUID, userProfile: UserProfile): Sighting

    /**
     * Retrieves a list of sightings for the specified alert.
     *
     * @param alertId the `key` of the [Alert] for which the sightings are being retrieved.
     * @param userProfile The user requesting the sightings.
     * @return The specified sightings.
     * @throws NoSuchElementException if the alert does not exist.
     */
    fun listSightings(alertId: UUID, userProfile: UserProfile): List<Sighting>

    /**
     * Adds a sighting to the specified [Alert].
     *
     * @param alertId The `key` of the [Alert] to which the sighting is being added.
     * @param userProfile The user profile of the user adding the sighting.
     * @param sighting The sighting to be added.
     * @return The added sighting.
     * @throws NoSuchElementException if the alert does not exist.
     *
     */
    fun addSighting(alertId: UUID, userProfile: UserProfile, sighting: Sighting): Sighting

    /**
     * Updates a sighting for the specified alert, if the sighting was created is owned by the specified user.
     *
     * @param alertId The `key` of the alert for which the sighting is being updated.
     * @param sightingId The `key` for the sighting being updated.
     * @param userProfile The user profile updating the sighting.
     * @param sighting The sighting to be updated.
     * @return The updated sighting.
     * @throws NoSuchElementException if the sighting does not exist or is not associated with the specified alert.
     */
    fun updateSighting(alertId: UUID, sightingId: UUID, userProfile: UserProfile,
                        sighting: Sighting): Sighting

    /*
     * Deletes a sighting for the specified alert, if the alert or the sighting is owned by the specified user.
     *
     * @param alertId The `key` of the alert for which the sighting is being deleted.
     * @param sightingId The `key` of the sighting to be deleted.
     * @param userProfile The user profile of the user deleting the sighting.
     * @throws NoSuchElementException if the sighting does not exist or is not associated with the specified alert.
     */
    fun deleteSighting(alertId: UUID, sightingId: UUID, userProfile: UserProfile,)
}