package edu.cnm.deepdive.petamber.server.controller

import edu.cnm.deepdive.petamber.server.service.SightingService
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/sightings")
class SightingControllers(private val service: SightingService) {

    }