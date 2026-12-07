package edu.cnm.deepdive.petamber.server.repository

import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface AlertRepository : JpaRepository<Alert, Long> {
    fun findByExternalKey(externalKey: UUID): Alert?
    fun findByOwnerOrderByCreatedDesc(owner: UserProfile): List<Alert>
    fun findByStatusOrderByLastSeenTimestampDesc(status: Alert.Status): List<Alert>
    fun findBySpeciesIgnoreCaseAndStatusOrderByLastSeenTimestampDesc(species: String, status: Alert.Status): List<Alert>
}