package edu.cnm.deepdive.petamber.server.repository

import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserProfileRepository : JpaRepository<UserProfile, Long> {
    fun findByExternalKey(externalKey: UUID): UserProfile?
    fun findByOauthKey(oauthKey: String): UserProfile?
    fun findByEmail(email: String): UserProfile?
    fun findAllByOrderByDisplayNameAsc(): List<UserProfile>
}