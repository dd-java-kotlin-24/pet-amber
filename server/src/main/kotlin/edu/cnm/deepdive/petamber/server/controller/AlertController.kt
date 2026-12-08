package edu.cnm.deepdive.petamber.server.controller

import com.fasterxml.jackson.annotation.JsonView
import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.service.AlertService
import edu.cnm.deepdive.petamber.server.service.UserProfileService
import edu.cnm.deepdive.petamber.server.view.AlertViews
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.util.UUID

@RestController
@RequestMapping("/alerts")
class AlertController(
    private val service: AlertService,
    private val userProfileService: UserProfileService
) {

    @GetMapping
    @JsonView(AlertViews.Public::class)
    fun findAlerts(
        @RequestParam latitude: Double,
        @RequestParam longitude: Double,
        @RequestParam distance: Double
    ): List<Alert> {
        if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0 || !distance.isFinite() || distance < 0) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid coordinates or distance.")
        }
        return service.findAlerts(latitude, longitude, distance)
    }

    @GetMapping("/{key}")
    @JsonView(AlertViews.Public::class)
    fun getAlert(@PathVariable key: UUID): Alert = service.getAlert(userProfileService.getRequestor(), key)

    @PostMapping
    @JsonView(AlertViews.Public::class)
    fun addAlert(
        @RequestBody @JsonView(AlertViews.Create::class) @Validated(AlertViews.Create::class) body: Alert
    ): ResponseEntity<Alert> {
        val created = service.addAlert(body, userProfileService.getRequestor())
        val location = ServletUriComponentsBuilder.fromCurrentRequestUri()
            .path("/{key}").buildAndExpand(requireNotNull(created.externalKey)).toUri()
        return ResponseEntity.created(location).body(created)
    }

    @PutMapping("/{key}")
    @JsonView(AlertViews.Public::class)
    fun updateAlert(
        @PathVariable key: UUID,
        @RequestBody @JsonView(AlertViews.Update::class) @Validated(AlertViews.Update::class) body: Alert
    ): Alert = service.updateAlert(body, userProfileService.getRequestor(), key)

    @DeleteMapping("/{key}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteAlert(@PathVariable key: UUID) {
        service.deleteAlert(userProfileService.getRequestor(), key)
    }

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleMissingAlert() = Unit

}