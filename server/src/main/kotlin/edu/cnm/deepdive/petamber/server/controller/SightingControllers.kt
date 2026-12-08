package edu.cnm.deepdive.petamber.server.controller

import com.fasterxml.jackson.annotation.JsonView
import edu.cnm.deepdive.petamber.server.model.entity.Sighting
import edu.cnm.deepdive.petamber.server.service.AlertService
import edu.cnm.deepdive.petamber.server.service.SightingService
import edu.cnm.deepdive.petamber.server.service.UserProfileService
import edu.cnm.deepdive.petamber.server.view.SightingViews
import jakarta.validation.Valid
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.time.Instant
import java.util.UUID

@RestController
@RequestMapping("/alerts/{key}/sighting")
class SightingControllers(
    private val service: SightingService,
    private val alertService: AlertService,
    private val userProfileService: UserProfileService
) {

    @GetMapping
    @JsonView(SightingViews.Public::class)
    fun listSightings(@PathVariable key: UUID): List<Sighting> =
        service.listSightings(key, userProfileService.getRequestor())

    @GetMapping("/{sightingId}")
    @JsonView(SightingViews.Public::class)
    fun getSighting(@PathVariable key: UUID, @PathVariable sightingId: UUID): Sighting =
        service.getSighting(key, sightingId, userProfileService.getRequestor())

    @PostMapping
    @JsonView(SightingViews.Public::class)
    fun addSighting(@PathVariable key: UUID, @Valid @RequestBody body: NewSighting): ResponseEntity<Sighting> {
        val requestor = userProfileService.getRequestor()
        val alert = alertService.getAlert(requestor, key)
        val created = service.addSighting(
            key,
            requestor,
            Sighting(
                alert = alert,
                spotter = requestor,
                timestamp = body.timestamp,
                latitude = body.latitude,
                longitude = body.longitude,
                address = body.address,
                photoUrl = body.photoUrl,
                locationDescription = body.locationDescription,
                direction = body.direction,
                directionNotes = body.directionNotes,
                notes = body.notes
            )
        )
        val location = ServletUriComponentsBuilder.fromCurrentRequestUri()
            .path("/{sightingId}").buildAndExpand(requireNotNull(created.externalKey)).toUri()
        return ResponseEntity.created(location).body(created)
    }

    @PutMapping("/{sightingId}")
    @JsonView(SightingViews.Public::class)
    fun updateSighting(
        @PathVariable key: UUID,
        @PathVariable sightingId: UUID,
        @Valid @RequestBody body: SightingUpdate
    ): Sighting {
        val requestor = userProfileService.getRequestor()
        val stored = service.getSighting(key, sightingId, requestor)
        val changes = Sighting(
            alert = stored.alert,
            spotter = requestor,
            timestamp = stored.timestamp,
            latitude = stored.latitude,
            longitude = stored.longitude,
            photoUrl = body.photoUrl,
            locationDescription = body.locationDescription,
            direction = body.direction,
            directionNotes = body.directionNotes,
            notes = body.notes
        )
        return service.updateSighting(key, sightingId, requestor, changes)
    }

    @DeleteMapping("/{sightingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteSighting(@PathVariable key: UUID, @PathVariable sightingId: UUID) {
        service.deleteSighting(key, sightingId, userProfileService.getRequestor())
    }

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleMissingSighting() = Unit

    data class NewSighting(
        val timestamp: Instant,
        @field:DecimalMin("-90") @field:DecimalMax("90") val latitude: Double,
        @field:DecimalMin("-180") @field:DecimalMax("180") val longitude: Double,
        @field:Size(max = 255) val address: String? = null,
        @field:Size(max = 1024) val photoUrl: String? = null,
        @field:Size(max = 255) val locationDescription: String? = null,
        val direction: Sighting.Direction? = null,
        @field:Size(max = 255) val directionNotes: String? = null,
        val notes: String? = null
    )

    data class SightingUpdate(
        @field:Size(max = 1024) val photoUrl: String? = null,
        @field:Size(max = 255) val locationDescription: String? = null,
        val direction: Sighting.Direction? = null,
        @field:Size(max = 255) val directionNotes: String? = null,
        val notes: String? = null
    )

}