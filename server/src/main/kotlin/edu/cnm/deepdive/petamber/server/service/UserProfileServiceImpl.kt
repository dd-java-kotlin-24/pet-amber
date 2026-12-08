package edu.cnm.deepdive.petamber.server.service

import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import edu.cnm.deepdive.petamber.server.repository.UserProfileRepository
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
internal class UserProfileServiceImpl(private val repository: UserProfileRepository) :
    UserProfileService {

    @Transactional
    override fun getOrCreateUserProfile(
        oauthKey: String,
        displayName: String,
        email: String,
        avatarUrl: String?,
        phoneNumber: String?
    ): UserProfile =
        repository.findByOauthKey(oauthKey) ?: repository.save(
            UserProfile().apply {
                this.oauthKey = oauthKey
                this.displayName = displayName
                this.email = email
                this.avatarUrl = avatarUrl
                this.phoneNumber = phoneNumber
            }
        )

    override fun getUserProfile(key: UUID): UserProfile =
        repository.findByExternalKey(key) ?: throw NoSuchElementException("User profile not found.")

    @Transactional
    override fun updateUserProfile(userChanges: UserProfile, requestor: UserProfile): UserProfile =
        repository.save(
            getRequestorProfile(requestor).apply {
                displayName = userChanges.displayName
                email = userChanges.email
                avatarUrl = userChanges.avatarUrl
                phoneNumber = userChanges.phoneNumber
            }
        )

    @Transactional
    override fun deleteUserProfile(requestor: UserProfile) {
        repository.delete(getRequestorProfile(requestor))
    }

    override fun getRequestor(): UserProfile {
        return SecurityContextHolder.getContext().authentication?.principal as UserProfile
    }

    private fun getRequestorProfile(requestor: UserProfile): UserProfile {
        val id = requestor.id ?: throw NoSuchElementException("Requesting user profile not found.")
        return repository.findById(id)
            .orElseThrow { NoSuchElementException("Requesting user profile not found.") }
    }
}
