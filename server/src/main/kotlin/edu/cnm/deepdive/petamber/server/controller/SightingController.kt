package edu.cnm.deepdive.petamber.server.controller

import com.fasterxml.jackson.annotation.JsonView
import edu.cnm.deepdive.petamber.server.model.entity.Sighting
import edu.cnm.deepdive.petamber.server.service.SightingService
import edu.cnm.deepdive.petamber.server.service.UserProfileService
import edu.cnm.deepdive.petamber.server.view.SightingViews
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
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.util.UUID

@RestController
@RequestMapping("/alerts/{key}/sighting")
class SightingController(
    private val service: SightingService,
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
    fun addSighting(
        @PathVariable key: UUID,
        @RequestBody @JsonView(SightingViews.Create::class) @Validated(SightingViews.Create::class) body: Sighting
    ): ResponseEntity<Sighting> {
        val created = service.addSighting(key, userProfileService.getRequestor(), body)
        val location = ServletUriComponentsBuilder.fromCurrentRequestUri()
            .path("/{sightingId}").buildAndExpand(requireNotNull(created.externalKey)).toUri()
        return ResponseEntity.created(location).body(created)
    }

    @PutMapping("/{sightingId}")
    @JsonView(SightingViews.Public::class)
    fun updateSighting(
        @PathVariable key: UUID,
        @PathVariable sightingId: UUID,
        @RequestBody @JsonView(SightingViews.Update::class) @Validated(SightingViews.Update::class) body: Sighting
    ): Sighting = service.updateSighting(key, sightingId, userProfileService.getRequestor(), body)

    @DeleteMapping("/{sightingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteSighting(@PathVariable key: UUID, @PathVariable sightingId: UUID) {
        service.deleteSighting(key, sightingId, userProfileService.getRequestor())
    }

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleMissingSighting() = Unit

}