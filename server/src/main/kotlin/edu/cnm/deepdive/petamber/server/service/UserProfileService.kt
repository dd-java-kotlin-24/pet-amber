package edu.cnm.deepdive.petamber.server.service

import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import java.util.UUID


interface UserProfileService {
    /**
     * Retrieves the user profile associated with the specified OAuth key, or creates a new profile if
     * none exists and saves it to the database.
     *
     * @param oauthKey The unique OAuth identifier for the user.
     * @param displayName The display name to assign to a newly created user profile.
     * @param email The [email] address to assign to a newly created user profile.
     * @param avatarUrl The optional avatar image URL to assign to a newly created user profile.
     * @param phoneNumber The optional phone number to assign to a newly created user profile.
     * @return The existing or newly created [UserProfile].
     */
    fun getOrCreateUserProfile(
        oauthKey: String,
        displayName: String,
        email: String,
        avatarUrl: String? = null,
        phoneNumber: String? = null,
    ): UserProfile

    /**
     * Retrieves the user profile associated with the specified key.
     *
     * @param key The unique identifier for the user profile.
     * @return The existing [UserProfile].
     * @throws NoSuchElementException If no user profile exists with the specified key.
     */
    fun getUserProfile(key: UUID): UserProfile

    /**
     * Updates the user profile making the request and writes it to the database.
     *
     * @param userChanges The changes to apply to the user profile.
     * @param requestor The user profile making the request.
     * @return The updated user profile.
     */
    fun updateUserProfile(
        userChanges: UserProfile,
        requestor: UserProfile
    ): UserProfile

    /**
     * Deletes the user profile associated making the request.
     *
     * @param requestor The user profile making the request.
     */
    fun deleteUserProfile(
        requestor: UserProfile
    )
    // TODO: Add list for querying squad groups or volunteers at a later point.

    /**
     * Retrieves the user profile associated with the requestor.
     *
     * @return The existing [UserProfile].
     */
    fun getRequestor(): UserProfile

}