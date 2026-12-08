package edu.cnm.deepdive.petamber.server.controller

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonView
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import edu.cnm.deepdive.petamber.server.service.UserProfileService
import edu.cnm.deepdive.petamber.server.view.UserProfileViews
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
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
@RequestMapping("/users")
@Validated
class UserProfileController(private val service: UserProfileService) {

    @GetMapping("/me")
    @JsonView(UserProfileViews.Restricted::class)
    fun getCurrentProfile(@AuthenticationPrincipal requestor: UserProfile?): UserProfile =
        requireRequestor(requestor)

    @GetMapping("/{key}")
    @JsonView(UserProfileViews.Public::class)
    fun getProfile(
        @PathVariable key: UUID,
        @AuthenticationPrincipal requestor: UserProfile?
    ): ProfileSummary {
        requireRequestor(requestor)
        val profile = service.getUserProfile(key)
        return ProfileSummary(profile.externalKey, profile.displayName, profile.avatarUrl)
    }

    @PutMapping("/me")
    @JsonView(UserProfileViews.Restricted::class)
    fun updateCurrentProfile(
        @AuthenticationPrincipal requestor: UserProfile?,
        @Valid @RequestBody update: UserProfile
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
    @ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "User does not exist")
    fun handleMissingProfile() = Unit

    @ExceptionHandler(DataIntegrityViolationException::class)
    @ResponseStatus(value = HttpStatus.CONFLICT, reason = "Display name conflicts with existing user")
    fun handleProfileConflict() = Unit

    private fun requireRequestor(requestor: UserProfile?): UserProfile =
        requestor ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

    @JsonInclude(JsonInclude.Include.NON_NULL)
    data class ProfileSummary(val key: UUID?, val displayName: String, val avatarUrl: String?)
}
