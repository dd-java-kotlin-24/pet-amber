package edu.cnm.deepdive.petamber.server.repository

import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface UserProfileRepository : JpaRepository<UserProfile, Long> {
    fun findByExternalKey(externalKey: UUID): UserProfile?
    fun findByOauthKey(oauthKey: String): UserProfile?
    fun findByEmail(email: String): UserProfile?
    fun findAllByOrderByDisplayNameAsc(): List<UserProfile>

    @Modifying
    @Query(
        value = """
            insert into user_profile (external_key, oauth_key, display_name, email, avatar_url, phone_number, created)
            values (:externalKey, :oauthKey, :displayName, :email, :avatarUrl, :phoneNumber, current_timestamp)
            on conflict (oauth_key) do nothing
        """,
        nativeQuery = true
    )
    fun insertIfOauthKeyAbsent(
        @Param("externalKey") externalKey: UUID,
        @Param("oauthKey") oauthKey: String,
        @Param("displayName") displayName: String,
        @Param("email") email: String,
        @Param("avatarUrl") avatarUrl: String?,
        @Param("phoneNumber") phoneNumber: String?
    ): Int
}
