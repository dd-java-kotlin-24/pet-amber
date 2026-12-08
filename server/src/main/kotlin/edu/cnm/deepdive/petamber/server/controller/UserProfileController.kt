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
    fun getCurrentProfile(): UserProfile =
        service.getRequestor()

    @GetMapping("/{key}")
    @JsonView(UserProfileViews.Public::class)
    fun getProfile(
        @PathVariable key: UUID,
    ): UserProfile =
        service.getUserProfile(key)

    @PutMapping("/me")
    @JsonView(UserProfileViews.Restricted::class)
    fun updateCurrentProfile(
        @Valid @RequestBody update: UserProfile
    ): UserProfile =
        service.updateUserProfile(update, service.getRequestor())

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteCurrentProfile() {
        service.deleteUserProfile(service.getRequestor())
    }

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "User does not exist")
    fun handleMissingProfile() = Unit

    @ExceptionHandler(DataIntegrityViolationException::class)
    @ResponseStatus(value = HttpStatus.CONFLICT, reason = "Display name conflicts with existing user")
    fun handleProfileConflict() = Unit

}
