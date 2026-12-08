package edu.cnm.deepdive.petamber.server.repository

import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.model.entity.Sighting
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SightingRepository : JpaRepository<Sighting, Long> {
    fun findByExternalKey(externalKey: UUID): Sighting?
    fun findByExternalKeyAndAlert_ExternalKey(externalKey: UUID, alertExternalKey: UUID): Sighting?
    fun findByAlertOrderBySightingTimestampDesc(alert: Alert): List<Sighting>
    fun findBySpotterOrderBySightingTimestampDesc(spotter: UserProfile): List<Sighting>
}