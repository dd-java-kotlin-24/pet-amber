package edu.cnm.deepdive.petamber.server.service

import edu.cnm.deepdive.petamber.server.model.entity.Sighting


interface SightingService {

    fun getSighting(): Sighting

    fun createSighting(sighting: Sighting): Sighting

    fun updateSighting(sighting: Sighting): Sighting

    fun deleteSighting(sighting: Sighting)
}