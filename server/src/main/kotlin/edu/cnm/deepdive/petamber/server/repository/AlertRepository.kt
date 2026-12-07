package edu.cnm.deepdive.petamber.server.repository

import edu.cnm.deepdive.petamber.server.model.entity.Alert
import edu.cnm.deepdive.petamber.server.model.entity.UserProfile
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface AlertRepository : JpaRepository<Alert, Long> {
    fun findByExternalKey(externalKey: UUID): Alert?
    fun findByExternalKeyAndOwner_Id(externalKey: UUID, ownerId: Long): Alert?
    fun findByOwnerOrderByCreatedDesc(owner: UserProfile): List<Alert>

    @Query("""
        select alert from Alert alert
        left join Sighting sighting on sighting.alert = alert
        where alert.status = :status
        group by alert
        order by max(sighting.sightingTimestamp) desc nulls last
    """)
    fun findByStatusOrderByLastSeenTimestampDesc(@Param("status") status: Alert.Status): List<Alert>

    @Query("""
        select alert from Alert alert
        left join Sighting sighting on sighting.alert = alert
        where upper(alert.species) = upper(:species) and alert.status = :status
        group by alert
        order by max(sighting.sightingTimestamp) desc nulls last
    """)
    fun findBySpeciesIgnoreCaseAndStatusOrderByLastSeenTimestampDesc(
        @Param("species") species: String,
        @Param("status") status: Alert.Status
    ): List<Alert>

    @Query("""
        select locatedAlert as alert, locatedAlert.status as status,
               sighting.latitude as latitude, sighting.longitude as longitude
        from Sighting sighting join sighting.alert locatedAlert
        where not exists (
            select 1 from Sighting later
            where later.alert = locatedAlert and (
                later.sightingTimestamp > sighting.sightingTimestamp or
                (later.sightingTimestamp = sighting.sightingTimestamp and later.id > sighting.id)
            )
        )
    """)
    fun findLatestSightingLocations(): List<SightingLocation>

    interface SightingLocation {
        val alert: Alert
        val status: Alert.Status
        val latitude: Double
        val longitude: Double
    }
}
