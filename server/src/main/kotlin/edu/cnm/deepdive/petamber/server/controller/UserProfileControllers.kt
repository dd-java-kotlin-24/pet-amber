package edu.cnm.deepdive.petamber.server.controller

import com.fasterxml.jackson.annotation.JsonInclude
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import edu.cnm.deepdive.petamber.server.service.UserProfileService
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@RestController
@RequestMapping("/user-profiles")
class UserProfileControllers(private val service: UserProfileService) {

    @GetMapping("/me")
    fun getCurrentProfile(@AuthenticationPrincipal requestor: UserProfile?): UserProfile =
        requireRequestor(requestor)

    @GetMapping("/{key}")
    fun getProfile(
        @PathVariable key: UUID,
        @AuthenticationPrincipal requestor: UserProfile?
    ): ProfileSummary {
        requireRequestor(requestor)
        val profile = service.getUserProfile(key)
        return ProfileSummary(profile.externalKey, profile.displayName, profile.avatarUrl)
    }

    @PutMapping("/me")
    fun updateCurrentProfile(
        @AuthenticationPrincipal requestor: UserProfile?,
        @Valid @RequestBody update: ProfileUpdate
    ): UserProfile {
        val profile = requireRequestor(requestor)
        val changes = UserProfile(
            oauthKey = profile.oauthKey,
            displayName = update.displayName,
            email = update.email,
            avatarUrl = update.avatarUrl,
            phoneNumber = update.phoneNumber
        )
        return service.updateUserProfile(changes, profile)
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteCurrentProfile(@AuthenticationPrincipal requestor: UserProfile?) {
        service.deleteUserProfile(requireRequestor(requestor))
    }

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleMissingProfile() = Unit

    @ExceptionHandler(DataIntegrityViolationException::class)
    @ResponseStatus(HttpStatus.CONFLICT)
    fun handleProfileConflict() = Unit

    private fun requireRequestor(requestor: UserProfile?): UserProfile =
        requestor ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

    data class ProfileUpdate(
        @field:NotBlank @field:Size(max = 100) val displayName: String,
        @field:NotBlank @field:Email @field:Size(max = 255) val email: String,
        @field:Size(max = 1024) val avatarUrl: String? = null,
        @field:Size(max = 30) val phoneNumber: String? = null
    )

    @JsonInclude(JsonInclude.Include.NON_NULL)
    data class ProfileSummary(val key: UUID?, val displayName: String, val avatarUrl: String?)
}
